package com.example.proyekdenjul

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyekdenjul.databinding.FragmentAccountBinding
import com.example.proyekdenjul.databinding.FragmentHomeBinding
import com.example.proyekdenjul.databinding.FragmentMapsBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.Locale

/**
 * FILE KUMPULAN LOGIKA UTAMA (HOME, MAPS, ACCOUNT, HISTORY)
 * Digabung agar struktur proyek simpel untuk laporan.
 */

// --- 1. HOME FRAGMENT ---
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val dataBank = ArrayList<BankSampah>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = BankAdapter(requireContext(), dataBank)
        binding.listBankHome.adapter = adapter

        val db = FirebaseDatabase.getInstance().reference
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null) {
            db.child("transactions").orderByChild("userId").equalTo(uid).addValueEventListener(object : ValueEventListener {
                override fun onDataChange(s: DataSnapshot) {
                    var total = 0
                    for (item in s.children) {
                        val rStr = item.child("totalReward").value.toString().replace(Regex("[^0-9]"), "")
                        total += rStr.toIntOrNull() ?: 0
                    }
                    binding.tvTotalBalance.text = String.format(Locale.getDefault(), "Rp %,d", total)
                }
                override fun onCancelled(e: DatabaseError) {}
            })
        }

        binding.btnGoToHistory.setOnClickListener {
            startActivity(Intent(requireContext(), HistoryActivity::class.java))
        }

        db.child("bank_sampah").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                dataBank.clear()
                for (i in s.children) i.getValue(BankSampah::class.java)?.let { dataBank.add(it) }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(e: DatabaseError) {}
        })

        binding.listBankHome.setOnItemClickListener { _, _, i, _ ->
            val sel = dataBank[i]
            startActivity(Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra("nama", sel.nama); putExtra("lat", sel.lat); putExtra("lng", sel.lng)
                putExtra("h_plastik", sel.hargaPlastik); putExtra("h_kertas", sel.hargaKertas); putExtra("h_logam", sel.hargaLogam)
                putExtra("img", sel.imageResName)
            })
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

// --- 2. MAPS FRAGMENT ---
class MapsFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapsBinding? = null
    private val binding get() = _binding!!
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentMapsBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (childFragmentManager.findFragmentById(R.id.mainMap) as SupportMapFragment).getMapAsync(this)
    }
    override fun onMapReady(map: GoogleMap) {
        FirebaseDatabase.getInstance().getReference("bank_sampah").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                map.clear()
                val builder = LatLngBounds.Builder()
                var has = false
                for (i in s.children) {
                    val b = i.getValue(BankSampah::class.java) ?: continue
                    val pos = LatLng(b.lat, b.lng)
                    map.addMarker(MarkerOptions().position(pos).title(b.nama).snippet(b.alamat))
                    builder.include(pos); has = true
                }
                if (has) map.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150))
            }
            override fun onCancelled(e: DatabaseError) {}
        })
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

// --- 3. ACCOUNT FRAGMENT ---
class AccountFragment : Fragment() {
    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("users").child(uid).get().addOnSuccessListener {
                binding.tvAccountName.text = it.child("nama").value.toString().uppercase()
            }
        }
        binding.btnLogoutAccount.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java).apply { 
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK 
            })
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

// --- 4. HISTORY ACTIVITY (Dipindah ke sini agar simpel) ---
class HistoryActivity : AppCompatActivity() {
    private val listHistory = ArrayList<Transaction>()
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val rv = findViewById<RecyclerView>(R.id.rvHistory)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = HistoryAdapter(listHistory)
        rv.adapter = adapter

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("transactions").orderByChild("userId").equalTo(uid)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(s: DataSnapshot) {
                        listHistory.clear()
                        for (i in s.children) i.getValue(Transaction::class.java)?.let { listHistory.add(it) }
                        listHistory.reverse()
                        adapter.notifyDataSetChanged()
                        findViewById<TextView>(R.id.tvEmpty).visibility = if (listHistory.isEmpty()) View.VISIBLE else View.GONE
                    }
                    override fun onCancelled(e: DatabaseError) {}
                })
        }
    }
}
