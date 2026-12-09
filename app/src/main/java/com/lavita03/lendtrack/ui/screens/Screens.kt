package com.lavita03.lendtrack.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.lavita03.lendtrack.data.CATEGORIES
import com.lavita03.lendtrack.data.DateUtils
import com.lavita03.lendtrack.data.Direction
import com.lavita03.lendtrack.data.Loan
import com.lavita03.lendtrack.data.LoanStatus
import com.lavita03.lendtrack.data.getStatus
import com.lavita03.lendtrack.navigation.Routes
import com.lavita03.lendtrack.ui.components.AppTopBar
import com.lavita03.lendtrack.ui.components.BottomNavBar
import com.lavita03.lendtrack.ui.components.DateField
import com.lavita03.lendtrack.ui.components.LoanCard
import com.lavita03.lendtrack.ui.components.StatusBadge
import com.lavita03.lendtrack.ui.components.SummaryCard
import com.lavita03.lendtrack.ui.theme.StatusBlue
import com.lavita03.lendtrack.ui.theme.StatusGreen
import com.lavita03.lendtrack.ui.theme.StatusRed
import com.lavita03.lendtrack.ui.theme.Teal
import com.lavita03.lendtrack.viewmodel.LoanViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** Layar 1: Splash Screen. Tampil 1,5 detik lalu pindah ke Dashboard. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500)
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Teal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo sederhana: lingkaran putih bertuliskan "LT"
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("LT", color = Teal, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "LendTrack",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Item Lending & Borrowing Tracker",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/** Layar 2: Dashboard berisi ringkasan dan 5 pinjaman dengan tenggat terdekat. */
@Composable
fun DashboardScreen(viewModel: LoanViewModel, navController: NavController) {
    val loans by viewModel.allLoans.collectAsStateWithLifecycle()

    // Hitung ringkasan (otomatis berubah setiap data berubah)
    val activeLoans = loans.filter { it.returnDate == null }
    val lentCount = activeLoans.count { it.direction == Direction.LENT }
    val borrowedCount = activeLoans.count { it.direction == Direction.BORROWED }
    val overdueCount = loans.count { it.getStatus() == LoanStatus.TERLAMBAT }
    val nearestDue = activeLoans.sortedBy { it.dueDate }.take(5)

    Scaffold(
        topBar = { AppTopBar("LendTrack") },
        bottomBar = { BottomNavBar(navController, Routes.DASHBOARD) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.form()) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pinjaman")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryCard("Sedang Dipinjamkan", lentCount, Teal, Modifier.weight(1f))
                    SummaryCard("Sedang Saya Pinjam", borrowedCount, StatusBlue, Modifier.weight(1f))
                    SummaryCard("Terlambat", overdueCount, StatusRed, Modifier.weight(1f))
                }
            }
            item {
                Text(
                    "Tenggat Terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (nearestDue.isEmpty()) {
                item {
                    Text(
                        "Belum ada pinjaman aktif. Tekan tombol + untuk menambah.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(nearestDue, key = { it.id }) { loan ->
                LoanCard(loan = loan, onClick = { navController.navigate(Routes.detail(loan.id)) })
            }
        }
    }
}

/** Layar 3: Daftar Pinjaman dengan pencarian dan filter. */
@Composable
fun LoanListScreen(viewModel: LoanViewModel, navController: NavController) {
    val loans by viewModel.filteredLoans.collectAsStateWithLifecycle()
    val keyword by viewModel.keyword.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val directionFilter by viewModel.directionFilter.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { AppTopBar("Daftar Pinjaman") },
        bottomBar = { BottomNavBar(navController, Routes.LIST) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.form()) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pinjaman")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search bar: hasil langsung berubah saat mengetik
            OutlinedTextField(
                value = keyword,
                onValueChange = { viewModel.setKeyword(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Cari nama barang atau nama orang") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (keyword.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setKeyword("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true
            )

            // Chip filter status
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Status:", style = MaterialTheme.typography.labelLarge)
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { viewModel.setStatusFilter(null) },
                    label = { Text("Semua") }
                )
                LoanStatus.entries.forEach { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { viewModel.setStatusFilter(status) },
                        label = { Text(status.label) }
                    )
                }
            }

            // Chip filter arah
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Arah:", style = MaterialTheme.typography.labelLarge)
                FilterChip(
                    selected = directionFilter == null,
                    onClick = { viewModel.setDirectionFilter(null) },
                    label = { Text("Semua") }
                )
                listOf(Direction.LENT, Direction.BORROWED).forEach { direction ->
                    FilterChip(
                        selected = directionFilter == direction,
                        onClick = { viewModel.setDirectionFilter(direction) },
                        label = { Text(Direction.label(direction)) }
                    )
                }
            }

            if (loans.isEmpty()) {
                Text(
                    "Tidak ada data yang cocok.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(loans, key = { it.id }) { loan ->
                    LoanCard(loan = loan, onClick = { navController.navigate(Routes.detail(loan.id)) })
                }
            }
        }
    }
}

/** Layar 6: Riwayat, berisi pinjaman yang sudah Dikembalikan. */
@Composable
fun HistoryScreen(viewModel: LoanViewModel, navController: NavController) {
    val loans by viewModel.allLoans.collectAsStateWithLifecycle()
    val returnedLoans = loans
        .filter { it.returnDate != null }
        .sortedByDescending { it.returnDate }

    Scaffold(
        topBar = { AppTopBar("Riwayat") },
        bottomBar = { BottomNavBar(navController, Routes.HISTORY) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (returnedLoans.isEmpty()) {
                item {
                    Text(
                        "Belum ada barang yang dikembalikan.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(returnedLoans, key = { it.id }) { loan ->
                LoanCard(
                    loan = loan,
                    onClick = { navController.navigate(Routes.detail(loan.id)) },
                    extraInfo = "Dikembalikan: ${DateUtils.format(loan.returnDate!!)}"
                )
            }
        }
    }
}

/**
 * Layar 4: Form Tambah / Edit.
 * loanId = -1 berarti tambah data baru; selain itu berarti edit data lama.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanFormScreen(viewModel: LoanViewModel, loanId: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val isEdit = loanId != -1

    // State isi form
    var itemName by rememberSaveable { mutableStateOf("") }
    var direction by rememberSaveable { mutableStateOf("") }
    var personName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(CATEGORIES[0]) }
    var loanDate by rememberSaveable { mutableStateOf(DateUtils.today()) }
    var dueDate by rememberSaveable { mutableStateOf(DateUtils.today() + 7 * DateUtils.DAY_MILLIS) }
    var note by rememberSaveable { mutableStateOf("") }

    var formLoaded by rememberSaveable { mutableStateOf(false) }
    var existingLoan by remember { mutableStateOf<Loan?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    // Mode edit: isi form dengan data lama
    if (isEdit) {
        LaunchedEffect(loanId) {
            val loan = viewModel.getLoan(loanId).first()
            if (loan != null) {
                existingLoan = loan
                if (!formLoaded) {
                    itemName = loan.itemName
                    direction = loan.direction
                    personName = loan.personName
                    category = loan.category
                    loanDate = loan.loanDate
                    dueDate = loan.dueDate
                    note = loan.note ?: ""
                    formLoaded = true
                }
            }
        }
    }

    Scaffold(
        topBar = { AppTopBar(if (isEdit) "Edit Pinjaman" else "Tambah Pinjaman", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Nama barang (wajib)
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Nama Barang *") },
                isError = submitted && itemName.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Pilihan arah (wajib)
            Text("Arah Pinjaman *", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = direction == Direction.LENT,
                    onClick = { direction = Direction.LENT },
                    label = { Text("Dipinjamkan (ke orang lain)") }
                )
                FilterChip(
                    selected = direction == Direction.BORROWED,
                    onClick = { direction = Direction.BORROWED },
                    label = { Text("Dipinjam (dari orang lain)") }
                )
            }

            // Nama orang (wajib)
            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = {
                    Text(if (direction == Direction.BORROWED) "Nama Pemilik Barang *" else "Nama Peminjam *")
                },
                isError = submitted && personName.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Dropdown kategori
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    CATEGORIES.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                category = option
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // DatePicker tanggal pinjam dan tenggat
            DateField("Tanggal Pinjam", loanDate) { loanDate = it }
            DateField("Tanggal Tenggat", dueDate) { dueDate = it }

            // Catatan (opsional)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan error validasi
            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    submitted = true
                    val error = viewModel.validate(itemName, personName, direction, loanDate, dueDate)
                    if (error != null) {
                        errorMessage = error
                    } else {
                        val loan = Loan(
                            id = existingLoan?.id ?: 0,
                            itemName = itemName.trim(),
                            direction = direction,
                            personName = personName.trim(),
                            category = category,
                            loanDate = loanDate,
                            dueDate = dueDate,
                            returnDate = existingLoan?.returnDate,
                            note = note.trim().ifBlank { null }
                        )
                        viewModel.saveLoan(loan)
                        Toast.makeText(context, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan")
            }
        }
    }
}

/** Layar 5: Detail Pinjaman, dengan tombol Edit, Hapus, dan Tandai Sudah Kembali. */
@Composable
fun LoanDetailScreen(
    viewModel: LoanViewModel,
    loanId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    // remember agar Flow tidak dibuat ulang setiap layar digambar ulang
    val loanFlow = remember(loanId) { viewModel.getLoan(loanId) }
    val loan by loanFlow.collectAsStateWithLifecycle(initialValue = null)
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { AppTopBar("Detail Pinjaman", onBack = onBack) }
    ) { innerPadding ->
        val data = loan
        if (data == null) {
            Text("Memuat data...", modifier = Modifier.padding(innerPadding).padding(16.dp))
            return@Scaffold
        }

        val status = data.getStatus()
        // Lama pinjam: dari tanggal pinjam sampai hari ini atau tanggal kembali
        val endDate = data.returnDate ?: DateUtils.today()
        val loanDays = DateUtils.daysBetween(data.loanDate, endDate).coerceAtLeast(0)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            data.itemName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(status)
                    }
                    Spacer(Modifier.padding(4.dp))
                    HorizontalDivider()
                    DetailRow("Arah", Direction.label(data.direction))
                    DetailRow(
                        if (data.direction == Direction.LENT) "Peminjam" else "Pemilik",
                        data.personName
                    )
                    DetailRow("Kategori", data.category)
                    DetailRow("Tanggal Pinjam", DateUtils.format(data.loanDate))
                    DetailRow("Tanggal Tenggat", DateUtils.format(data.dueDate))
                    DetailRow(
                        "Tanggal Kembali",
                        data.returnDate?.let { DateUtils.format(it) } ?: "-"
                    )
                    DetailRow("Lama Pinjam", "$loanDays hari")
                    DetailRow("Catatan", data.note ?: "-")
                }
            }

            // Tombol Tandai Sudah Kembali (hanya jika belum kembali)
            if (status != LoanStatus.DIKEMBALIKAN) {
                Button(
                    onClick = {
                        viewModel.markAsReturned(data)
                        Toast.makeText(context, "Ditandai sudah kembali", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusGreen)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Tandai Sudah Kembali")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Edit")
                }
                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Hapus")
                }
            }
        }

        // Dialog konfirmasi hapus
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Catatan?") },
                text = { Text("Catatan \"${data.itemName}\" akan dihapus permanen.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.deleteLoan(data)
                        Toast.makeText(context, "Data dihapus", Toast.LENGTH_SHORT).show()
                        onBack()
                    }) { Text("Hapus", color = StatusRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            label,
            modifier = Modifier.weight(0.4f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            modifier = Modifier.weight(0.6f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
