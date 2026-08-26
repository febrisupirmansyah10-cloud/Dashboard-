package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debt_records")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "HUTANG" (Saya berhutang) or "PIUTANG" (Orang lain berhutang ke saya)
    val personName: String, // Nama pemberi hutang / peminjam
    val totalAmount: Long, // Total pokok pinjaman
    val paidAmount: Long = 0L, // Total yang sudah dicicil/dibayar
    val dueDateMillis: Long? = null, // Tanggal jatuh tempo (opsional)
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false, // Lunas atau belum
    val contactPhone: String = "", // Nomor telepon/WA opsional untuk pengingat
    val notes: String = ""
)
