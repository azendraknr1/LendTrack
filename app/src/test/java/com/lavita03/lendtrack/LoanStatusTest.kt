package com.lavita03.lendtrack

import com.lavita03.lendtrack.data.DateUtils
import com.lavita03.lendtrack.data.Direction
import com.lavita03.lendtrack.data.Loan
import com.lavita03.lendtrack.data.LoanStatus
import com.lavita03.lendtrack.data.getStatus
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test aturan status otomatis (klik kanan file ini > Run). */
class LoanStatusTest {

    private val day = DateUtils.DAY_MILLIS
    private val today = 20000 * day

    private fun sampleLoan(due: Long, returned: Long? = null) = Loan(
        itemName = "Charger",
        direction = Direction.LENT,
        personName = "Budi",
        category = "Elektronik",
        loanDate = today - 3 * day,
        dueDate = due,
        returnDate = returned
    )

    @Test
    fun belumLewatTenggat_statusDipinjam() {
        assertEquals(LoanStatus.DIPINJAM, sampleLoan(due = today + day).getStatus(today))
    }

    @Test
    fun tenggatHariIni_masihDipinjam() {
        assertEquals(LoanStatus.DIPINJAM, sampleLoan(due = today).getStatus(today))
    }

    @Test
    fun lewatTenggat_statusTerlambat() {
        assertEquals(LoanStatus.TERLAMBAT, sampleLoan(due = today - day).getStatus(today))
    }

    @Test
    fun sudahKembali_statusDikembalikan() {
        assertEquals(
            LoanStatus.DIKEMBALIKAN,
            sampleLoan(due = today - day, returned = today).getStatus(today)
        )
    }
}
