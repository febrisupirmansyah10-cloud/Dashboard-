package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DebtRed
import com.example.ui.theme.PiutangBlue
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddDebtDialog(
    initialType: String = "HUTANG", // "HUTANG" or "PIUTANG"
    onDismiss: () -> Unit,
    onSave: (
        type: String,
        personName: String,
        totalAmount: Long,
        dueDateMillis: Long?,
        contactPhone: String,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(initialType) } // "HUTANG" or "PIUTANG"
    var personName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDateMillis by remember { mutableStateOf<Long?>(null) }
    var contactPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    val isHutang = selectedType == "HUTANG"
    val themeColor = if (isHutang) DebtRed else PiutangBlue

    val calendar = Calendar.getInstance().apply {
        if (dueDateMillis != null) timeInMillis = dueDateMillis!!
        else add(Calendar.DAY_OF_MONTH, 14) // default 2 weeks ahead
    }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                dueDateMillis = newCal.timeInMillis
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (isHutang) "Catat Hutang Baru" else "Catat Piutang Baru",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = themeColor
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Type Selector: Hutang vs Piutang
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedType == "HUTANG",
                        onClick = { selectedType = "HUTANG" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Hutang Saya", fontWeight = FontWeight.Bold)
                    }
                    SegmentedButton(
                        selected = selectedType == "PIUTANG",
                        onClick = { selectedType = "PIUTANG" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Piutang Teman", fontWeight = FontWeight.Bold)
                    }
                }

                // Person / Entity Name
                OutlinedTextField(
                    value = personName,
                    onValueChange = {
                        personName = it
                        nameError = false
                    },
                    label = {
                        Text(if (isHutang) "Hutang ke Siapa / Lembaga" else "Nama Teman / Peminjam")
                    },
                    placeholder = {
                        Text(if (isHutang) "cth: Mas Budi, Bank BCA, Toko Maju" else "cth: Andi, Rian, Mbak Siti")
                    },
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Nama tidak boleh kosong") }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_person_name_input")
                )

                // Total Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        amountText = digits
                        amountError = false
                    },
                    label = { Text("Total Pokok Pinjaman (Rp)") },
                    placeholder = { Text("0") },
                    isError = amountError,
                    supportingText = if (amountError) {
                        { Text("Nominal harus lebih dari 0") }
                    } else {
                        val num = amountText.toLongOrNull() ?: 0L
                        if (num > 0) {
                            { Text(CurrencyUtils.formatRupiah(num)) }
                        } else null
                    },
                    visualTransformation = CurrencyVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_amount_input")
                )

                // Quick Amount Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(500000L, 1000000L, 2000000L, 5000000L).forEach { quickNominal ->
                        SuggestionChip(
                            onClick = {
                                val current = amountText.toLongOrNull() ?: 0L
                                amountText = (current + quickNominal).toString()
                            },
                            shape = RoundedCornerShape(50),
                            label = { Text("+${CurrencyUtils.formatRupiahPlain(quickNominal)}") }
                        )
                    }
                }

                // Due Date Picker (Optional)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tanggal Jatuh Tempo (Opsional)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (dueDateMillis != null) CurrencyUtils.formatDate(dueDateMillis!!) else "Belum diatur (Klik untuk atur)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (dueDateMillis != null) FontWeight.Bold else FontWeight.Normal,
                                color = if (dueDateMillis != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                        }
                        if (dueDateMillis != null) {
                            IconButton(onClick = { dueDateMillis = null }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus Jatuh Tempo",
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Pilih Jatuh Tempo",
                                tint = themeColor
                            )
                        }
                    }
                }

                // Contact Phone / WhatsApp
                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("No. HP / WhatsApp (Opsional)") },
                    placeholder = { Text("cth: 08123456789") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / Keterangan (Opsional)") },
                    placeholder = { Text("cth: Pinjam untuk renovasi, transfer via BCA") },
                    maxLines = 2,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    var hasError = false
                    if (personName.isBlank()) {
                        nameError = true
                        hasError = true
                    }
                    if (amount <= 0L) {
                        amountError = true
                        hasError = true
                    }
                    if (!hasError) {
                        onSave(
                            selectedType,
                            personName.trim(),
                            amount,
                            dueDateMillis,
                            contactPhone.trim(),
                            notes.trim()
                        )
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier.testTag("save_debt_button")
            ) {
                Text(if (isHutang) "Simpan Hutang" else "Simpan Piutang")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50)
            ) {
                Text("Batal")
            }
        }
    )
}
