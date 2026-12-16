package com.nestly.kost

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.nestly.kost.api.ApiConfig
import com.nestly.kost.api.Penghuni
import com.nestly.kost.api.PenghuniResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailActivity : AppCompatActivity() {

    private var idPenghuni: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val tvJudul: TextView = findViewById(R.id.tvJudulDetail)
        val tvInfoKamar: TextView = findViewById(R.id.tvDetailInfoKamar)
        val etKode: EditText = findViewById(R.id.etEditKode)
        val etNama: EditText = findViewById(R.id.etEditNama)
        val etHp: EditText = findViewById(R.id.etEditHp)
        val etKamarId: EditText = findViewById(R.id.etEditKamarId)
        val btnUpdate: Button = findViewById(R.id.btnUpdatePenyewa)
        val btnDelete: Button = findViewById(R.id.btnDeletePenyewa)

        idPenghuni = intent.getIntExtra("ID_PENGHUNI", 0)
        val isEditMode = intent.getBooleanExtra("MODE_EDIT", true)

        if (!isEditMode) {
            tvJudul.text = "Detail Penghuni"
            etKode.isEnabled = false
            etNama.isEnabled = false
            etHp.isEnabled = false
            etKamarId.isEnabled = false
            btnUpdate.visibility = View.GONE
        } else {
            tvJudul.text = "Edit Data Penghuni"
        }

        if (idPenghuni != 0) {
            ApiConfig.apiService.getDetailPenghuni(idPenghuni).enqueue(object : Callback<PenghuniResponse> {
                override fun onResponse(call: Call<PenghuniResponse>, response: Response<PenghuniResponse>) {
                    if (response.isSuccessful && response.body()?.status == true) {
                        val data = response.body()?.data
                        if (data != null) {
                            tvInfoKamar.text = "Kamar ${data.kode_kamar ?: "-"} (${data.tipe_kamar ?: "-"}) • Status: ${data.status_kamar ?: "-"}"
                            etKode.setText(data.kode_penghuni ?: "")
                            etNama.setText(data.nama ?: "")
                            etHp.setText(data.no_hp ?: "")
                            etKamarId.setText(data.kamar_id?.toString() ?: "")
                        }
                    }
                }

                override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                    Toast.makeText(this@DetailActivity, "Gagal memuat detail", Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnUpdate.setOnClickListener {
            val kodeBaru = etKode.text.toString().trim()
            val namaBaru = etNama.text.toString().trim()
            val hpBaru = etHp.text.toString().trim()
            val kamarIdBaru = etKamarId.text.toString().trim().toIntOrNull()

            if (kodeBaru.isEmpty() || namaBaru.isEmpty()) {
                Toast.makeText(this, "Kode dan Nama wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dataUpdate = Penghuni(
                id = idPenghuni,
                kode_penghuni = kodeBaru,
                nama = namaBaru,
                no_hp = hpBaru,
                kamar_id = kamarIdBaru
            )

            ApiConfig.apiService.updatePenghuni(dataUpdate).enqueue(object : Callback<PenghuniResponse> {
                override fun onResponse(call: Call<PenghuniResponse>, response: Response<PenghuniResponse>) {
                    if (response.isSuccessful && response.body()?.status == true) {
                        Toast.makeText(this@DetailActivity, "Data berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@DetailActivity, "Gagal update: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                    Toast.makeText(this@DetailActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Data Penghuni")
                .setMessage("Yakin ingin menghapus data penghuni ini?")
                .setPositiveButton("Ya, Hapus") { _, _ ->
                    ApiConfig.apiService.deletePenghuni(idPenghuni).enqueue(object : Callback<PenghuniResponse> {
                        override fun onResponse(call: Call<PenghuniResponse>, response: Response<PenghuniResponse>) {
                            if (response.isSuccessful && response.body()?.status == true) {
                                Toast.makeText(this@DetailActivity, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this@DetailActivity, "Gagal menghapus: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }

                        override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                            Toast.makeText(this@DetailActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}