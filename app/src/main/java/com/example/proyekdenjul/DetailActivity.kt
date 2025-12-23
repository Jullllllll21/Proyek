package com.example.proyekdenjul

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.text.SimpleDateFormat
import java.util.*

class DetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private var lat: Double = 0.0
    private var lng: Double = 0.0
    private var namaBank: String? = ""
    private var hPlastik: Int = 0
    private var hKertas: Int = 0
    private var hLogam: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // 1. Ambil Data
        namaBank = intent.getStringExtra("nama")
        val alamat = intent.getStringExtra("alamat")
        val imgName = intent.getStringExtra("img")
        hPlastik = intent.getIntExtra("h_plastik", 0)
        hKertas = intent.getIntExtra("h_kertas", 0)
        hLogam = intent.getIntExtra("h_logam", 0)
        lat = intent.getDoubleExtra("lat", 0.0)
        lng = intent.getDoubleExtra("lng", 0.0)

        findViewById<TextView>(R.id.dNama).text = namaBank
        findViewById<TextView>(R.id.dAlamat).text = alamat

        // 2. Set Gambar
        // 2. SET GAMBAR SESUAI NAMA BANK / KATEGORI  (INI BAGIAN YANG BENAR)

        val ivDetail = findViewById<ImageView>(R.id.imgDetail)

        when {
            namaBank?.contains("ORGANIK", true) == true -> {
                ivDetail.setImageResource(R.drawable.organik)
            }
            namaBank?.contains("ANORGANIK", true) == true -> {
                ivDetail.setImageResource(R.drawable.anorganik)
            }
            namaBank?.contains("B3", true) == true -> {
                ivDetail.setImageResource(R.drawable.b3)
            }
            namaBank?.contains("KERTAS", true) == true -> {
                ivDetail.setImageResource(R.drawable.kertas)
            }
            namaBank?.contains("LOGAM", true) == true -> {
                ivDetail.setImageResource(R.drawable.logam)
            }
            else -> {
                ivDetail.setImageResource(R.drawable.ic_launcher_background)
            }
        }


        // 3. Komponen
        val etNamaJual = findViewById<EditText>(R.id.etNamaJual)
        val etHPJual = findViewById<EditText>(R.id.etHPJual)
        val etJumlah = findViewById<EditText>(R.id.etJumlah)
        val rgJenis = findViewById<RadioGroup>(R.id.rgJenis)
        val btnHitung = findViewById<Button>(R.id.btnHitung)
        val cardResult = findViewById<CardView>(R.id.cardResult)
        
        // Komponen Struk
        val tvResNama = findViewById<TextView>(R.id.tvResNama)
        val tvResHP = findViewById<TextView>(R.id.tvResHP)
        val tvResAntrian = findViewById<TextView>(R.id.tvResAntrian)
        val tvResJam = findViewById<TextView>(R.id.tvResJam)
        val tvResBarang = findViewById<TextView>(R.id.tvResBarang)
        val tvResBerat = findViewById<TextView>(R.id.tvResBerat)
        val tvTotalReward = findViewById<TextView>(R.id.tvTotalReward)
        val ivQR = findViewById<ImageView>(R.id.ivQRCode)

        // Dinamisasi Radio Button
        val rb1 = findViewById<RadioButton>(R.id.rbPlastik)
        val rb2 = findViewById<RadioButton>(R.id.rbKertas)
        val rb3 = findViewById<RadioButton>(R.id.rbLogam)
        when {
            namaBank?.contains("ANORGANIK", true) == true -> {
                rb1.text = "Plastik"; rb2.text = "Kertas/Kardus"; rb3.text = "Logam/Besi"
            }
            namaBank?.contains("ORGANIK", true) == true -> {
                rb1.text = "Sisa Makanan"; rb2.text = "Daun Kering"; rb3.text = "Sampah Dapur"
            }
            namaBank?.contains("B3", true) == true -> {
                rb1.text = "Baterai"; rb2.text = "Lampu"; rb3.text = "Aki/Elektronik"
            }
        }

        btnHitung.setOnClickListener {
            val sNama = etNamaJual.text.toString()
            val sHP = etHPJual.text.toString()
            val sJumlah = etJumlah.text.toString()
            val selectedId = rgJenis.checkedRadioButtonId

            if (sNama.isEmpty() || sHP.isEmpty() || sJumlah.isEmpty() || selectedId == -1) {
                Toast.makeText(this, "Lengkapi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jumlah = sJumlah.toDoubleOrNull() ?: 0.0
            val rbSelected = findViewById<RadioButton>(selectedId)
            val jenisBarang = rbSelected.text.toString()
            val hargaSatuan = when (selectedId) {
                R.id.rbPlastik -> hPlastik
                R.id.rbKertas -> hKertas
                R.id.rbLogam -> hLogam
                else -> 0
            }

            val total = (jumlah * hargaSatuan).toInt()
            val jam = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val antrian = "SW-" + (100..999).random()

            // Tampilkan Struk
            tvResNama.text = "Nama: $sNama"
            tvResHP.text = "No. HP: $sHP"
            tvResAntrian.text = "No. Antrian: $antrian"
            tvResJam.text = "Jam Kedatangan: $jam"
            tvResBarang.text = "Jenis: $jenisBarang"
            tvResBerat.text = "Berat: $sJumlah Kg"
            tvTotalReward.text = "Total Reward: Rp " + String.format("%,d", total)

            // Simpan ke Firebase
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                val transId = FirebaseDatabase.getInstance().getReference("transactions").push().key
                val trans = Transaction(transId ?: "", userId, namaBank ?: "", sNama, sHP, antrian, jam, jenisBarang, "$sJumlah Kg", "Rp " + String.format("%,d", total))
                FirebaseDatabase.getInstance().getReference("transactions").child(transId!!).setValue(trans)
            }

            ivQR.setImageBitmap(generateQRCode("Antrian: $antrian\nNama: $sNama"))
            cardResult.visibility = View.VISIBLE
        }

        val mapFragment = supportFragmentManager.findFragmentById(R.id.miniMap) as SupportMapFragment?
        mapFragment?.getMapAsync(this)
    }

    private fun generateQRCode(text: String): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val lokasi = LatLng(lat, lng)
        googleMap.addMarker(MarkerOptions().position(lokasi).title(namaBank))
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lokasi, 17f))
    }
}
