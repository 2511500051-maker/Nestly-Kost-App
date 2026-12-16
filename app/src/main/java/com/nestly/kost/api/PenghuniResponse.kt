package com.nestly.kost.api

data class PenghuniResponse(
    val status: Boolean,
    val message: String,
    val data: DataWrapper?
)

data class DataWrapper(
    val total_data: Int? = 0,
    val data_penghuni: List<Penghuni>? = emptyList(),
    val id: Int? = null,
    val kode_penghuni: String? = null,
    val nama: String? = null,
    val no_hp: String? = null,
    val kamar_id: Int? = null,
    val kode_kamar: String? = null,
    val tipe_kamar: String? = null,
    val status_kamar: String? = null
)

data class Penghuni(
    val id: Int = 0,
    val kode_penghuni: String,
    val nama: String,
    val no_hp: String,
    val kamar_id: Int? = null,
    val kode_kamar: String? = "-",
    val tipe_kamar: String? = "-",
    val status_kamar: String? = "-"
)