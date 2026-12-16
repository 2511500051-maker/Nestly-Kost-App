package com.nestly.kost

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nestly.kost.api.ApiConfig
import com.nestly.kost.api.Penghuni
import com.nestly.kost.api.PenghuniResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var tvKoneksi: TextView
    private lateinit var rvPenghuni: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnCari: Button
    private lateinit var btnReset: Button
    private lateinit var btnTambah: Button
    private lateinit var adapter: PenghuniAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvKoneksi = findViewById(R.id.tvKoneksi)
        rvPenghuni = findViewById(R.id.rvPenghuni)
        etSearch = findViewById(R.id.etSearchPenyewa)
        btnCari = findViewById(R.id.btnCari)
        btnReset = findViewById(R.id.btnReset)
        btnTambah = findViewById(R.id.btnTambah)

        adapter = PenghuniAdapter(
            listPenghuni = emptyList(),
            onDetailClick = { penghuniTerpilih ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("ID_PENGHUNI", penghuniTerpilih.id)
                intent.putExtra("MODE_EDIT", false)
                startActivity(intent)
            },
            onEditClick = { penghuniTerpilih ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("ID_PENGHUNI", penghuniTerpilih.id)
                intent.putExtra("MODE_EDIT", true)
                startActivity(intent)
            },
            onDeleteClick = { penghuniTerpilih ->
                konfirmasiHapus(penghuniTerpilih)
            }
        )

        rvPenghuni.layoutManager = LinearLayoutManager(this)
        rvPenghuni.adapter = adapter

        ambilDataPenghuni(null)

        btnCari.setOnClickListener {
            val keyword = etSearch.text.toString().trim()
            ambilDataPenghuni(keyword)
        }

        btnReset.setOnClickListener {
            etSearch.setText("")
            ambilDataPenghuni(null)
        }

        btnTambah.setOnClickListener {
            startActivity(Intent(this, TambahpenghuniActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val keyword = etSearch.text.toString().trim()
        ambilDataPenghuni(keyword.ifEmpty { null })
    }

    private fun ambilDataPenghuni(keyword: String?) {
        ApiConfig.apiService.getPenghuni(keyword).enqueue(object : Callback<PenghuniResponse> {
            override fun onResponse(
                call: Call<PenghuniResponse>,
                response: Response<PenghuniResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == true) {
                    val dataList = response.body()?.data?.data_penghuni ?: emptyList()
                    tvKoneksi.text = "Data Penghuni (${dataList.size})"
                    adapter.updateData(dataList)
                } else if (response.code() == 404) {
                    tvKoneksi.text = "Data tidak ditemukan"
                    adapter.updateData(emptyList())
                    Toast.makeText(this@MainActivity, "Status 404: Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                } else {
                    tvKoneksi.text = "Gagal memuat (${response.code()})"
                    adapter.updateData(emptyList())
                }
            }

            override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                tvKoneksi.text = "Koneksi gagal"
                Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun konfirmasiHapus(penghuni: Penghuni) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus ${penghuni.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                ApiConfig.apiService.deletePenghuni(penghuni.id)
                    .enqueue(object : Callback<PenghuniResponse> {
                        override fun onResponse(
                            call: Call<PenghuniResponse>,
                            response: Response<PenghuniResponse>
                        ) {
                            if (response.isSuccessful && response.body()?.status == true) {
                                Toast.makeText(this@MainActivity, "Status ${response.code()}: Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                                ambilDataPenghuni(null)
                            } else {
                                Toast.makeText(this@MainActivity, "Gagal menghapus (${response.code()})", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                            Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}