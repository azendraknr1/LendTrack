package com.lavita03.lendtrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lavita03.lendtrack.data.AppDatabase
import com.lavita03.lendtrack.data.DateUtils
import com.lavita03.lendtrack.data.Loan
import com.lavita03.lendtrack.data.LoanRepository
import com.lavita03.lendtrack.data.LoanStatus
import com.lavita03.lendtrack.data.getStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel = tempat menyimpan state (data yang ditampilkan) dan logika aplikasi.
 * Layar (Screen) hanya membaca state dari sini dan memanggil fungsinya.
 * Alur data: Screen -> ViewModel -> Repository -> DAO -> Room
 */
class LoanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        LoanRepository(AppDatabase.getDatabase(application).loanDao())

    /** Semua data pinjaman (dipakai Dashboard dan Riwayat). */
    val allLoans: StateFlow<List<Loan>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- State pencarian & filter (halaman Daftar Pinjaman) ----------
    private val _keyword = MutableStateFlow("")
    val keyword: StateFlow<String> = _keyword.asStateFlow()

    private val _statusFilter = MutableStateFlow<LoanStatus?>(null) // null = Semua
    val statusFilter: StateFlow<LoanStatus?> = _statusFilter.asStateFlow()

    private val _directionFilter = MutableStateFlow<String?>(null)  // null = Semua
    val directionFilter: StateFlow<String?> = _directionFilter.asStateFlow()

    /** Hasil pencarian yang sudah digabung dengan filter status dan arah. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredLoans: StateFlow<List<Loan>> = combine(
        _keyword.flatMapLatest { key ->
            if (key.isBlank()) repository.getAll() else repository.search(key.trim())
        },
        _statusFilter,
        _directionFilter
    ) { loans, status, direction ->
        loans.filter { loan ->
            (status == null || loan.getStatus() == status) &&
                (direction == null || loan.direction == direction)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setKeyword(value: String) { _keyword.value = value }
    fun setStatusFilter(status: LoanStatus?) { _statusFilter.value = status }
    fun setDirectionFilter(direction: String?) { _directionFilter.value = direction }

    /** Mengambil satu data berdasarkan id (untuk Detail dan Edit). */
    fun getLoan(id: Int): Flow<Loan?> = repository.getById(id)

    /**
     * Validasi input form. Mengembalikan pesan error, atau null jika valid.
     */
    fun validate(
        itemName: String,
        personName: String,
        direction: String,
        loanDate: Long,
        dueDate: Long
    ): String? = when {
        itemName.isBlank() -> "Nama barang wajib diisi"
        direction.isBlank() -> "Arah pinjaman wajib dipilih"
        personName.isBlank() -> "Nama orang wajib diisi"
        dueDate < loanDate -> "Tanggal tenggat tidak boleh sebelum tanggal pinjam"
        else -> null
    }

    /** CREATE (id = 0) atau UPDATE (id sudah ada). */
    fun saveLoan(loan: Loan) {
        viewModelScope.launch {
            if (loan.id == 0) repository.insert(loan) else repository.update(loan)
        }
    }

    /** DELETE */
    fun deleteLoan(loan: Loan) {
        viewModelScope.launch { repository.delete(loan) }
    }

    /** Tandai sudah kembali: tanggal kembali diisi tanggal hari ini. */
    fun markAsReturned(loan: Loan) {
        viewModelScope.launch {
            repository.update(loan.copy(returnDate = DateUtils.today()))
        }
    }
}
