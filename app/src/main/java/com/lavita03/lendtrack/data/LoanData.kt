package com.lavita03.lendtrack.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.Flow

/**
 * Entity = satu tabel di database Room.
 * Tabel "loans" menyimpan satu catatan pinjaman per baris.
 */
@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,      // nama barang
    val direction: String,     // "LENT" (Dipinjamkan) atau "BORROWED" (Dipinjam)
    val personName: String,    // nama peminjam / pemilik barang
    val category: String,      // kategori barang
    val loanDate: Long,        // tanggal pinjam (epoch millis)
    val dueDate: Long,         // tanggal tenggat (epoch millis)
    val returnDate: Long? = null, // tanggal kembali, null jika belum kembali
    val note: String? = null      // catatan opsional
)

/** Konstanta arah pinjaman. */
object Direction {
    const val LENT = "LENT"          // barang saya dipinjamkan ke orang lain
    const val BORROWED = "BORROWED"  // saya meminjam barang orang lain

    fun label(direction: String): String =
        if (direction == LENT) "Dipinjamkan" else "Dipinjam"
}

/** Daftar kategori barang. */
val CATEGORIES = listOf("Elektronik", "Buku", "Alat Tulis", "Pakaian", "Lainnya")

/** Status TIDAK disimpan di tabel, tetapi dihitung dari returnDate dan dueDate. */
enum class LoanStatus(val label: String) {
    DIPINJAM("Dipinjam"),
    TERLAMBAT("Terlambat"),
    DIKEMBALIKAN("Dikembalikan")
}

/**
 * Aturan status otomatis (sesuai PRD):
 * - Dikembalikan : jika tanggal kembali sudah terisi
 * - Terlambat    : jika belum kembali dan hari ini melewati tanggal tenggat
 * - Dipinjam     : selain dua kondisi di atas
 */
fun Loan.getStatus(today: Long = DateUtils.today()): LoanStatus = when {
    returnDate != null -> LoanStatus.DIKEMBALIKAN
    today > dueDate -> LoanStatus.TERLAMBAT
    else -> LoanStatus.DIPINJAM
}

/**
 * Fungsi bantu untuk tanggal.
 * Semua tanggal disimpan sebagai epoch millis pada jam 00:00 (UTC),
 * sama seperti nilai yang dikembalikan DatePicker Material 3.
 */
object DateUtils {
    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))

    /** Tanggal hari ini (jam 00:00) dalam millis. */
    fun today(): Long = LocalDate.now().toEpochDay() * DAY_MILLIS

    /** Membulatkan millis ke awal hari. */
    fun normalize(millis: Long): Long = Math.floorDiv(millis, DAY_MILLIS) * DAY_MILLIS

    /** Mengubah millis menjadi teks, contoh: "09 Des 2026". */
    fun format(millis: Long): String =
        LocalDate.ofEpochDay(Math.floorDiv(millis, DAY_MILLIS)).format(formatter)

    /** Selisih hari antara dua tanggal. */
    fun daysBetween(start: Long, end: Long): Long =
        Math.floorDiv(end, DAY_MILLIS) - Math.floorDiv(start, DAY_MILLIS)
}

/**
 * DAO (Data Access Object) = kumpulan perintah untuk mengakses tabel loans.
 * Fungsi "suspend" dijalankan di coroutine agar UI tidak macet.
 * Fungsi yang mengembalikan Flow akan otomatis mengirim data baru setiap tabel berubah.
 */
@Dao
interface LoanDao {

    @Insert
    suspend fun insert(loan: Loan)          // CREATE

    @Update
    suspend fun update(loan: Loan)          // UPDATE

    @Delete
    suspend fun delete(loan: Loan)          // DELETE

    @Query("SELECT * FROM loans ORDER BY dueDate ASC")
    fun getAll(): Flow<List<Loan>>          // READ semua data

    @Query("SELECT * FROM loans WHERE id = :id")
    fun getById(id: Int): Flow<Loan?>       // READ satu data

    @Query(
        "SELECT * FROM loans " +
            "WHERE itemName LIKE '%' || :keyword || '%' " +
            "OR personName LIKE '%' || :keyword || '%' " +
            "ORDER BY dueDate ASC"
    )
    fun search(keyword: String): Flow<List<Loan>>  // pencarian nama barang / nama orang
}

/**
 * Database Room bernama "lendtrack.db".
 * Memakai pola Singleton agar hanya ada satu objek database di seluruh aplikasi.
 */
@Database(entities = [Loan::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun loanDao(): LoanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lendtrack.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Repository = perantara antara ViewModel dan DAO.
 * ViewModel tidak langsung memanggil DAO, tetapi lewat Repository.
 */
class LoanRepository(private val loanDao: LoanDao) {

    fun getAll(): Flow<List<Loan>> = loanDao.getAll()

    fun getById(id: Int): Flow<Loan?> = loanDao.getById(id)

    fun search(keyword: String): Flow<List<Loan>> = loanDao.search(keyword)

    suspend fun insert(loan: Loan) = loanDao.insert(loan)

    suspend fun update(loan: Loan) = loanDao.update(loan)

    suspend fun delete(loan: Loan) = loanDao.delete(loan)
}
