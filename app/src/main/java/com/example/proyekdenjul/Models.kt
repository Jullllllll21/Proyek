package com.example.proyekdenjul

/**
 * FILE MODEL DATA (Disederhanakan)
 * Semua model data digabung di sini agar struktur file lebih simpel untuk laporan.
 */

// Model untuk data Bank Sampah
data class BankSampah(
    val id: Int = 0,
    val nama: String = "",
    val alamat: String = "",
    val jam: String = "",
    val fasilitas: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val hargaPlastik: Int = 0,
    val hargaKertas: Int = 0,
    val hargaLogam: Int = 0,
    val imageResName: String = ""
)

// Model untuk data Transaksi/Setoran
data class Transaction(
    val id: String = "",
    val userId: String = "",
    val bankNama: String = "",
    val nasabahNama: String = "",
    val nasabahHP: String = "",
    val noAntrian: String = "",
    val jamKedatangan: String = "",
    val jenisBarang: String = "",
    val berat: String = "",
    val totalReward: String = ""
)
