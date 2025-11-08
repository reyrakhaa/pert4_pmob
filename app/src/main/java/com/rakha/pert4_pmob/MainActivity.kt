package com.rakha.pert4_pmob

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rakha.pert4_pmob.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: WargaDatabase
    private lateinit var dao: WargaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = WargaDatabase.getDatabase(applicationContext)
        dao = db.wargaDao()

        val statusPernikahanItems = resources.getStringArray(R.array.status_pernikahan)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statusPernikahanItems)
        (binding.spinnerStatusPernikahan as? AutoCompleteTextView)?.setAdapter(adapter)
        (binding.spinnerStatusPernikahan as? AutoCompleteTextView)?.setText(statusPernikahanItems[0], false)

        loadDataWarga()

        binding.btnSimpanData.setOnClickListener {
            simpanData()
        }

        binding.btnResetData.setOnClickListener {
            resetData()
        }
    }

    private fun simpanData() {
        val nama = binding.etNamaLengkap.text.toString().trim()
        val nik = binding.etNIK.text.toString().trim()
        val kabupaten = binding.etKabupaten.text.toString().trim()
        val kecamatan = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRT.text.toString().trim()
        val rw = binding.etRW.text.toString().trim()

        val selectedJenisKelaminId = binding.rgJenisKelamin.checkedRadioButtonId
        val jenisKelamin = if (selectedJenisKelaminId == R.id.rbLakiLaki) "Laki-Laki" else "Perempuan"

        val statusPernikahan = binding.spinnerStatusPernikahan.text.toString()

        if (nik.length != 16) {
            Toast.makeText(this, "NIK harus 16 digit!", Toast.LENGTH_SHORT).show()
            return
        }

        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() ||
            desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val warga = Warga(
            nama = nama, nik = nik, kabupaten = kabupaten, kecamatan = kecamatan,
            desa = desa, rt = rt, rw = rw, jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        dao.insert(warga)
        Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
        loadDataWarga()

        clearForm()
    }

    private fun resetData() {
        dao.clearAndResetAllData()
        Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()

        clearForm()

        loadDataWarga()
    }

    private fun loadDataWarga() {
        val wargaList = dao.getAllWarga()
        if (wargaList.isEmpty()) {
            binding.tvDaftarWarga.text = "Belum ada data warga yang tersimpan."
        } else {
            val stringBuilder = StringBuilder()
            wargaList.forEachIndexed { index, warga ->
                stringBuilder.append("${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n")
                stringBuilder.append("   NIK: ${warga.nik}\n")
                stringBuilder.append("   Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n\n")
            }
            binding.tvDaftarWarga.text = stringBuilder.toString()
        }
    }

    private fun clearForm() {
        binding.etNamaLengkap.text?.clear()
        binding.etNIK.text?.clear()
        binding.etKabupaten.text?.clear()
        binding.etKecamatan.text?.clear()
        binding.etDesa.text?.clear()
        binding.etRT.text?.clear()
        binding.etRW.text?.clear()
        binding.rgJenisKelamin.clearCheck()

        val statusPernikahanItems = resources.getStringArray(R.array.status_pernikahan)
        (binding.spinnerStatusPernikahan as? AutoCompleteTextView)?.setText(statusPernikahanItems[0], false)
    }
}