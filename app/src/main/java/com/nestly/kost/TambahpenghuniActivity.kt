package com.nestly.kost

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nestly.kost.api.ApiConfig
import com.nestly.kost.api.Penghuni
import com.nestly.kost.api.PenghuniResponse
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TambahpenghuniActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_penghuni)

        val etKode: EditText = findViewById(R.id.etKodePenghuni)
        val etNama: EditText = findViewById(R.id.etNamaPenghuni)
        val etNoHp: EditText = findViewById(R.id.etNoHp)
        val etKamarId: EditText = findViewById(R.id.etKamarId)
        val btnSimpan: Button = findViewById(R.id.btnSimpan)
        val progressBar: ProgressBar = findViewById(R.id.progressBar)

        btnSimpan.setOnClickListener {
            val kode = etKode.text.toString().trim()
            val nama = etNama.text.toString().trim()
            val noHp = etNoHp.text.toString().trim()
            val kamarIdStr = etKamarId.text.toString().trim()

            if (kode.isEmpty()) {
                etKode.error = "Kode penghuni wajib diisi"
                return@setOnClickListener
            }
            if (nama.isEmpty()) {
                etNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (noHp.isEmpty()) {
                etNoHp.error = "No HP wajib diisi"
                return@setOnClickListener
            }

            val dataBaru = Penghuni(
                kode_penghuni = kode,
                nama = nama,
                no_hp = noHp,
                kamar_id = kamarIdStr.toIntOrNull()
            )

            progressBar.visibility = View.VISIBLE
            btnSimpan.isEnabled = false

            ApiConfig.apiService.tambahPenghuni(dataBaru).enqueue(object : Callback<PenghuniResponse> {
                override fun onResponse(call: Call<PenghuniResponse>, response: Response<PenghuniResponse>) {
                    progressBar.visibility = View.GONE
                    btnSimpan.isEnabled = true

                    if (response.isSuccessful && response.body()?.status == true) {
                        Toast.makeText(
                            this@TambahpenghuniActivity,
                            "Status ${response.code()} Created: Data berhasil ditambahkan!",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        val pesanError = try {
                            val errJson = response.errorBody()?.string()
                            JSONObject(errJson ?: "{}").optString("message", "Terjadi kesalahan")
                        } catch (e: Exception) {
                            "Terjadi kesalahan"
                        }

                        if (response.code() == 409) {
                            etKode.error = "Kode sudah dipakai"
                            Toast.makeText(
                                this@TambahpenghuniActivity,
                                "Status 409 Conflict: $pesanError",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                this@TambahpenghuniActivity,
                                "Status ${response.code()}: $pesanError",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<PenghuniResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    btnSimpan.isEnabled = true
                    Toast.makeText(this@TambahpenghuniActivity, "Gagal terhubung: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}