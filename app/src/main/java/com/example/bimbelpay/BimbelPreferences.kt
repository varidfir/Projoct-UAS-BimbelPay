package com.example.bimbelpay

import android.content.Context
import android.content.SharedPreferences

class BimbelPreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var namaBimbel: String
        get() = preferences.getString(KEY_NAMA_BIMBEL, DEFAULT_NAMA_BIMBEL) ?: DEFAULT_NAMA_BIMBEL
        set(value) {
            preferences.edit().putString(KEY_NAMA_BIMBEL, value).apply()
        }

    var sloganBimbel: String
        get() = preferences.getString(KEY_SLOGAN_BIMBEL, DEFAULT_SLOGAN_BIMBEL) ?: DEFAULT_SLOGAN_BIMBEL
        set(value) {
            preferences.edit().putString(KEY_SLOGAN_BIMBEL, value).apply()
        }

    var alamatBimbel: String
        get() = preferences.getString(KEY_ALAMAT_BIMBEL, "") ?: ""
        set(value) {
            preferences.edit().putString(KEY_ALAMAT_BIMBEL, value).apply()
        }

    var noTlpBimbel: String
        get() = preferences.getString(KEY_NO_TLP_BIMBEL, "") ?: ""
        set(value) {
            preferences.edit().putString(KEY_NO_TLP_BIMBEL, value).apply()
        }

    companion object {
        private const val PREF_NAME = "bimbelpay_preferences"
        private const val KEY_NAMA_BIMBEL = "key_nama_bimbel"
        private const val KEY_SLOGAN_BIMBEL = "key_slogan_bimbel"
        private const val KEY_ALAMAT_BIMBEL = "key_alamat_bimbel"
        private const val KEY_NO_TLP_BIMBEL = "key_no_tlp_bimbel"

        const val DEFAULT_NAMA_BIMBEL = "BimbelPay"
        const val DEFAULT_SLOGAN_BIMBEL = "Sistem Pembayaran Bimbingan Belajar"
    }
}
