package com.example.data.sync

import android.util.Log
import com.example.data.database.PosbinduDatabase
import com.example.data.model.Kader
import com.example.data.model.Kehadiran
import com.example.data.model.Pemeriksaan
import com.example.data.model.Warga
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class FirestoreSyncManager(
    private val firestore: FirebaseFirestore,
    private val database: PosbinduDatabase
) {
    private val TAG = "FirestoreSyncManager"

    private val wargaDao = database.wargaDao()
    private val kehadiranDao = database.kehadiranDao()
    private val pemeriksaanDao = database.pemeriksaanDao()
    private val kaderDao = database.kaderDao()

    private var wargaListener: ListenerRegistration? = null
    private var kehadiranListener: ListenerRegistration? = null
    private var pemeriksaanListener: ListenerRegistration? = null
    private var kaderListener: ListenerRegistration? = null

    fun startListening(scope: CoroutineScope) {
        stopListening()

        // 1. Listen to 'warga' collection
        wargaListener = firestore.collection("warga").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Log.w(TAG, "Error listening to warga", error)
                return@addSnapshotListener
            }
            if (snapshots != null) {
                scope.launch(Dispatchers.IO) {
                    try {
                        val remoteList = mutableListOf<Warga>()
                        val remoteNiks = mutableSetOf<String>()

                        for (doc in snapshots.documents) {
                            val data = doc.data ?: continue
                            val nik = (data["nik"] as? String) ?: doc.id
                            remoteNiks.add(nik)
                            val nama = (data["nama"] as? String) ?: ""
                            val tanggalLahir = (data["tanggalLahir"] as? String) ?: ""
                            val usia = ((data["usia"] as? Number)?.toInt()) ?: 0
                            val jenisKelamin = (data["jenisKelamin"] as? String) ?: "L"
                            val alamat = (data["alamat"] as? String) ?: ""
                            val noHp = (data["noHp"] as? String) ?: ""
                            val golonganDarah = (data["golonganDarah"] as? String) ?: "-"
                            val pekerjaan = (data["pekerjaan"] as? String) ?: ""
                            val riwayatKeluarga = (data["riwayatKeluargaPtm"] as? String) ?: ""
                            val merokok = (data["merokok"] as? Boolean) ?: false
                            val tglDaftar = ((data["tanggalDaftar"] as? Number)?.toLong()) ?: System.currentTimeMillis()

                            val existingLocal = wargaDao.getWargaByNik(nik)
                            val warga = Warga(
                                id = existingLocal?.id ?: 0L,
                                nik = nik,
                                nama = nama,
                                tanggalLahir = tanggalLahir,
                                usia = usia,
                                jenisKelamin = jenisKelamin,
                                alamat = alamat,
                                noHp = noHp,
                                golonganDarah = golonganDarah,
                                pekerjaan = pekerjaan,
                                riwayatKeluargaPtm = riwayatKeluarga,
                                merokok = merokok,
                                tanggalDaftar = tglDaftar
                            )
                            remoteList.add(warga)
                        }

                        // Upsert remote citizens into local Room
                        for (w in remoteList) {
                            val local = wargaDao.getWargaByNik(w.nik)
                            if (local == null) {
                                wargaDao.insert(w)
                            } else {
                                wargaDao.update(w.copy(id = local.id))
                            }
                        }

                        // Remove deleted citizens
                        val localAll = wargaDao.getAllWargaList()
                        for (loc in localAll) {
                            if (!remoteNiks.contains(loc.nik) && remoteNiks.isNotEmpty()) {
                                wargaDao.delete(loc)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error syncing warga from remote", e)
                    }
                }
            }
        }

        // 2. Listen to 'kehadiran' collection
        kehadiranListener = firestore.collection("kehadiran").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Log.w(TAG, "Error listening to kehadiran", error)
                return@addSnapshotListener
            }
            if (snapshots != null) {
                scope.launch(Dispatchers.IO) {
                    try {
                        for (doc in snapshots.documents) {
                            val data = doc.data ?: continue
                            val tanggal = (data["tanggal"] as? String) ?: ""
                            val nik = (data["nik"] as? String) ?: ""
                            if (tanggal.isBlank() || nik.isBlank()) continue

                            val jamHadir = (data["jamHadir"] as? String) ?: "08:00"
                            val nomorAntrean = ((data["nomorAntrean"] as? Number)?.toInt()) ?: 1
                            val namaWarga = (data["namaWarga"] as? String) ?: ""
                            val jenisKelamin = (data["jenisKelamin"] as? String) ?: "L"
                            val usia = ((data["usia"] as? Number)?.toInt()) ?: 0
                            val status = (data["statusPemeriksaan"] as? String) ?: "MENUNGGU"
                            val pemId = (data["pemeriksaanId"] as? Number)?.toLong()

                            val existingLocalWarga = wargaDao.getWargaByNik(nik)
                            val wargaId = existingLocalWarga?.id ?: 0L

                            val localKehadiran = kehadiranDao.getKehadiranByTanggalAndNik(tanggal, nik)
                            val k = Kehadiran(
                                id = localKehadiran?.id ?: 0L,
                                wargaId = wargaId,
                                nik = nik,
                                namaWarga = namaWarga,
                                jenisKelamin = jenisKelamin,
                                usia = usia,
                                tanggal = tanggal,
                                jamHadir = jamHadir,
                                nomorAntrean = nomorAntrean,
                                statusPemeriksaan = status,
                                pemeriksaanId = pemId
                            )
                            if (localKehadiran == null) {
                                kehadiranDao.insert(k)
                            } else {
                                kehadiranDao.update(k)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error syncing kehadiran from remote", e)
                    }
                }
            }
        }

        // 3. Listen to 'pemeriksaan' collection
        pemeriksaanListener = firestore.collection("pemeriksaan").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Log.w(TAG, "Error listening to pemeriksaan", error)
                return@addSnapshotListener
            }
            if (snapshots != null) {
                scope.launch(Dispatchers.IO) {
                    try {
                        val remotePemKeys = mutableSetOf<String>()
                        for (doc in snapshots.documents) {
                            val data = doc.data ?: continue
                            val nik = (data["nik"] as? String) ?: ""
                            val tanggal = (data["tanggal"] as? String) ?: ""
                            if (nik.isBlank() || tanggal.isBlank()) continue
                            val key = "${tanggal}_${nik}"
                            remotePemKeys.add(key)

                            val localWarga = wargaDao.getWargaByNik(nik)
                            val p = Pemeriksaan(
                                id = 0L,
                                wargaId = localWarga?.id ?: 0L,
                                nik = nik,
                                namaWarga = (data["namaWarga"] as? String) ?: "",
                                jenisKelamin = (data["jenisKelamin"] as? String) ?: "L",
                                usia = ((data["usia"] as? Number)?.toInt()) ?: 0,
                                tanggal = tanggal,
                                bulanTahun = (data["bulanTahun"] as? String) ?: "",
                                waktu = (data["waktu"] as? String) ?: "",
                                beratBadan = ((data["beratBadan"] as? Number)?.toDouble()) ?: 0.0,
                                tinggiBadan = ((data["tinggiBadan"] as? Number)?.toDouble()) ?: 0.0,
                                imt = ((data["imt"] as? Number)?.toDouble()) ?: 0.0,
                                kategoriImt = (data["kategoriImt"] as? String) ?: "Normal",
                                lingkarPinggang = ((data["lingkarPinggang"] as? Number)?.toDouble()) ?: 0.0,
                                isObesitasSentral = (data["isObesitasSentral"] as? Boolean) ?: false,
                                sistolik = ((data["sistolik"] as? Number)?.toInt()) ?: 0,
                                diastolik = ((data["diastolik"] as? Number)?.toInt()) ?: 0,
                                kategoriTensi = (data["kategoriTensi"] as? String) ?: "Normal",
                                gulaDarah = ((data["gulaDarah"] as? Number)?.toDouble()) ?: 0.0,
                                jenisGulaDarah = (data["jenisGulaDarah"] as? String) ?: "Sewaktu (GDS)",
                                kategoriGula = (data["kategoriGula"] as? String) ?: "Normal",
                                kolesterol = ((data["kolesterol"] as? Number)?.toDouble()) ?: 0.0,
                                kategoriKolesterol = (data["kategoriKolesterol"] as? String) ?: "Normal",
                                asamUrat = ((data["asamUrat"] as? Number)?.toDouble()) ?: 0.0,
                                kategoriAsamUrat = (data["kategoriAsamUrat"] as? String) ?: "Normal",
                                merokok = (data["merokok"] as? Boolean) ?: false,
                                kurangAktivitasFisik = (data["kurangAktivitasFisik"] as? Boolean) ?: false,
                                kurangSayurBuah = (data["kurangSayurBuah"] as? Boolean) ?: false,
                                konsumsiAlkohol = (data["konsumsiAlkohol"] as? Boolean) ?: false,
                                catatanEdukasi = (data["catatanEdukasi"] as? String) ?: "",
                                rujukPuskesmas = (data["rujukPuskesmas"] as? Boolean) ?: false,
                                alasanRujukan = (data["alasanRujukan"] as? String) ?: "",
                                namaPemeriksa = (data["namaPemeriksa"] as? String) ?: "Kader Posbindu"
                            )

                            // Check existing
                            val existing = pemeriksaanDao.getPemeriksaanByTanggalAndNik(tanggal, nik)
                            if (existing == null) {
                                val newId = pemeriksaanDao.insert(p)
                                // Update attendance status if waiting
                                val localKeh = kehadiranDao.getKehadiranByTanggalAndNik(tanggal, nik)
                                if (localKeh != null && localKeh.statusPemeriksaan != "SELESAI") {
                                    kehadiranDao.update(localKeh.copy(statusPemeriksaan = "SELESAI", pemeriksaanId = newId))
                                }
                            } else {
                                pemeriksaanDao.update(p.copy(id = existing.id))
                            }
                        }

                        // Remove deleted pemeriksaan if remote collection was loaded
                        if (remotePemKeys.isNotEmpty()) {
                            val localAllPem = pemeriksaanDao.getAllPemeriksaanList()
                            for (loc in localAllPem) {
                                val key = "${loc.tanggal}_${loc.nik}"
                                if (!remotePemKeys.contains(key)) {
                                    pemeriksaanDao.delete(loc)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error syncing pemeriksaan from remote", e)
                    }
                }
            }
        }

        // 4. Listen to 'kader' collection
        kaderListener = firestore.collection("kader").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Log.w(TAG, "Error listening to kader", error)
                return@addSnapshotListener
            }
            if (snapshots != null) {
                scope.launch(Dispatchers.IO) {
                    try {
                        val remoteUsernames = mutableSetOf<String>()
                        for (doc in snapshots.documents) {
                            val data = doc.data ?: continue
                            val username = (data["username"] as? String) ?: doc.id
                            remoteUsernames.add(username)
                            val nama = (data["nama"] as? String) ?: ""
                            val peran = (data["peran"] as? String) ?: ""
                            val password = (data["password"] as? String) ?: "123"
                            val namaPosbindu = (data["namaPosbindu"] as? String) ?: "Posbindu Melati 01"
                            val wilayahPuskesmas = (data["wilayahPuskesmas"] as? String) ?: "Puskesmas Pembina Wilayah"
                            val noHp = (data["noHp"] as? String) ?: ""

                            val existing = kaderDao.getKaderByUsername(username)
                            val k = Kader(
                                id = existing?.id ?: 0L,
                                username = username,
                                password = password,
                                nama = nama,
                                peran = peran,
                                namaPosbindu = namaPosbindu,
                                wilayahPuskesmas = wilayahPuskesmas,
                                noHp = noHp
                            )
                            if (existing == null) {
                                kaderDao.insert(k)
                            } else {
                                kaderDao.update(k)
                            }
                        }

                        // Remove deleted cadre
                        val allLocalKader = kaderDao.getAllKaderList()
                        for (loc in allLocalKader) {
                            if (!remoteUsernames.contains(loc.username) && remoteUsernames.isNotEmpty()) {
                                kaderDao.delete(loc)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error syncing kader from remote", e)
                    }
                }
            }
        }
    }

    fun stopListening() {
        wargaListener?.remove()
        wargaListener = null
        kehadiranListener?.remove()
        kehadiranListener = null
        pemeriksaanListener?.remove()
        pemeriksaanListener = null
        kaderListener?.remove()
        kaderListener = null
    }

    // --- Outbound Sync to Cloud Firestore ---

    private fun wargaToMap(warga: Warga): HashMap<String, Any> = hashMapOf(
        "nik" to warga.nik,
        "nama" to warga.nama,
        "tanggalLahir" to warga.tanggalLahir,
        "usia" to warga.usia,
        "jenisKelamin" to warga.jenisKelamin,
        "alamat" to warga.alamat,
        "noHp" to warga.noHp,
        "golonganDarah" to warga.golonganDarah,
        "pekerjaan" to warga.pekerjaan,
        "riwayatKeluargaPtm" to warga.riwayatKeluargaPtm,
        "merokok" to warga.merokok,
        "tanggalDaftar" to warga.tanggalDaftar
    )

    suspend fun syncWargaToRemote(warga: Warga) {
        try {
            firestore.collection("warga").document(warga.nik).set(wargaToMap(warga), SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to push warga to Firestore", e)
        }
    }

    suspend fun importDatabaseBatch(
        wargaList: List<Warga>,
        pemeriksaanList: List<Pemeriksaan>,
        replaceExisting: Boolean
    ) {
        withTimeoutOrNull(12000L) {
            try {
                if (replaceExisting) {
                    val collections = listOf("warga", "kehadiran", "pemeriksaan")
                    for (col in collections) {
                        val snap = firestore.collection(col).get().await()
                        val chunks = snap.documents.chunked(400)
                        for (chunk in chunks) {
                            val batch = firestore.batch()
                            for (doc in chunk) {
                                batch.delete(doc.reference)
                            }
                            batch.commit().await()
                        }
                    }
                }

                for (chunk in wargaList.chunked(400)) {
                    val batch = firestore.batch()
                    for (w in chunk) {
                        val ref = firestore.collection("warga").document(w.nik)
                        batch.set(ref, wargaToMap(w), SetOptions.merge())
                    }
                    batch.commit().await()
                }

                for (chunk in pemeriksaanList.chunked(400)) {
                    val batch = firestore.batch()
                    for (p in chunk) {
                        val docId = "${p.tanggal}_${p.nik}"
                        val ref = firestore.collection("pemeriksaan").document(docId)
                        val map = hashMapOf(
                            "nik" to p.nik,
                            "namaWarga" to p.namaWarga,
                            "jenisKelamin" to p.jenisKelamin,
                            "usia" to p.usia,
                            "tanggal" to p.tanggal,
                            "bulanTahun" to p.bulanTahun,
                            "waktu" to p.waktu,
                            "beratBadan" to p.beratBadan,
                            "tinggiBadan" to p.tinggiBadan,
                            "imt" to p.imt,
                            "kategoriImt" to p.kategoriImt,
                            "lingkarPinggang" to p.lingkarPinggang,
                            "isObesitasSentral" to p.isObesitasSentral,
                            "sistolik" to p.sistolik,
                            "diastolik" to p.diastolik,
                            "kategoriTensi" to p.kategoriTensi,
                            "gulaDarah" to p.gulaDarah,
                            "jenisGulaDarah" to p.jenisGulaDarah,
                            "kategoriGula" to p.kategoriGula,
                            "kolesterol" to p.kolesterol,
                            "kategoriKolesterol" to p.kategoriKolesterol,
                            "asamUrat" to p.asamUrat,
                            "kategoriAsamUrat" to p.kategoriAsamUrat,
                            "merokok" to p.merokok,
                            "kurangAktivitasFisik" to p.kurangAktivitasFisik,
                            "kurangSayurBuah" to p.kurangSayurBuah,
                            "konsumsiAlkohol" to p.konsumsiAlkohol,
                            "catatanEdukasi" to p.catatanEdukasi,
                            "rujukPuskesmas" to p.rujukPuskesmas,
                            "alasanRujukan" to p.alasanRujukan,
                            "namaPemeriksa" to p.namaPemeriksa
                        )
                        batch.set(ref, map, SetOptions.merge())
                    }
                    batch.commit().await()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed batch import to Firestore", e)
            }
        }
    }

    suspend fun deleteWargaFromRemote(warga: Warga) {
        try {
            firestore.collection("warga").document(warga.nik).delete().await()

            // Also delete related kehadiran documents
            val snapKeh = firestore.collection("kehadiran").whereEqualTo("nik", warga.nik).get().await()
            for (d in snapKeh.documents) {
                d.reference.delete()
            }

            // Also delete related pemeriksaan documents
            val snapPem = firestore.collection("pemeriksaan").whereEqualTo("nik", warga.nik).get().await()
            for (d in snapPem.documents) {
                d.reference.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete warga from Firestore", e)
        }
    }

    suspend fun syncKehadiranToRemote(kehadiran: Kehadiran) {
        try {
            val docId = "${kehadiran.tanggal}_${kehadiran.nik}"
            val map = hashMapOf(
                "tanggal" to kehadiran.tanggal,
                "nik" to kehadiran.nik,
                "namaWarga" to kehadiran.namaWarga,
                "jenisKelamin" to kehadiran.jenisKelamin,
                "usia" to kehadiran.usia,
                "jamHadir" to kehadiran.jamHadir,
                "nomorAntrean" to kehadiran.nomorAntrean,
                "statusPemeriksaan" to kehadiran.statusPemeriksaan,
                "pemeriksaanId" to (kehadiran.pemeriksaanId ?: 0L)
            )
            firestore.collection("kehadiran").document(docId).set(map, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to push kehadiran to Firestore", e)
        }
    }

    suspend fun syncPemeriksaanToRemote(pemeriksaan: Pemeriksaan) {
        try {
            val docId = "${pemeriksaan.tanggal}_${pemeriksaan.nik}"
            val map = hashMapOf(
                "nik" to pemeriksaan.nik,
                "namaWarga" to pemeriksaan.namaWarga,
                "jenisKelamin" to pemeriksaan.jenisKelamin,
                "usia" to pemeriksaan.usia,
                "tanggal" to pemeriksaan.tanggal,
                "bulanTahun" to pemeriksaan.bulanTahun,
                "waktu" to pemeriksaan.waktu,
                "beratBadan" to pemeriksaan.beratBadan,
                "tinggiBadan" to pemeriksaan.tinggiBadan,
                "imt" to pemeriksaan.imt,
                "kategoriImt" to pemeriksaan.kategoriImt,
                "lingkarPinggang" to pemeriksaan.lingkarPinggang,
                "isObesitasSentral" to pemeriksaan.isObesitasSentral,
                "sistolik" to pemeriksaan.sistolik,
                "diastolik" to pemeriksaan.diastolik,
                "kategoriTensi" to pemeriksaan.kategoriTensi,
                "gulaDarah" to pemeriksaan.gulaDarah,
                "jenisGulaDarah" to pemeriksaan.jenisGulaDarah,
                "kategoriGula" to pemeriksaan.kategoriGula,
                "kolesterol" to pemeriksaan.kolesterol,
                "kategoriKolesterol" to pemeriksaan.kategoriKolesterol,
                "asamUrat" to pemeriksaan.asamUrat,
                "kategoriAsamUrat" to pemeriksaan.kategoriAsamUrat,
                "merokok" to pemeriksaan.merokok,
                "kurangAktivitasFisik" to pemeriksaan.kurangAktivitasFisik,
                "kurangSayurBuah" to pemeriksaan.kurangSayurBuah,
                "konsumsiAlkohol" to pemeriksaan.konsumsiAlkohol,
                "catatanEdukasi" to pemeriksaan.catatanEdukasi,
                "rujukPuskesmas" to pemeriksaan.rujukPuskesmas,
                "alasanRujukan" to pemeriksaan.alasanRujukan,
                "namaPemeriksa" to pemeriksaan.namaPemeriksa
            )
            firestore.collection("pemeriksaan").document(docId).set(map, SetOptions.merge()).await()

            // Update kehadiran status to SELESAI in Firestore too
            val kehDocId = "${pemeriksaan.tanggal}_${pemeriksaan.nik}"
            firestore.collection("kehadiran").document(kehDocId).set(
                mapOf("statusPemeriksaan" to "SELESAI"),
                SetOptions.merge()
            ).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to push pemeriksaan to Firestore", e)
        }
    }

    suspend fun deletePemeriksaanFromRemote(pemeriksaan: Pemeriksaan) {
        try {
            val docId = "${pemeriksaan.tanggal}_${pemeriksaan.nik}"
            firestore.collection("pemeriksaan").document(docId).delete().await()

            // Update status kehadiran kembali ke MENUNGGU di cloud jika ada
            val kehDocId = "${pemeriksaan.tanggal}_${pemeriksaan.nik}"
            firestore.collection("kehadiran").document(kehDocId).set(
                mapOf(
                    "statusPemeriksaan" to "MENUNGGU",
                    "pemeriksaanId" to 0L
                ),
                SetOptions.merge()
            ).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete pemeriksaan from Firestore", e)
        }
    }

    suspend fun syncKaderToRemote(kader: Kader) {
        try {
            val map = hashMapOf(
                "username" to kader.username,
                "password" to kader.password,
                "nama" to kader.nama,
                "peran" to kader.peran,
                "namaPosbindu" to kader.namaPosbindu,
                "wilayahPuskesmas" to kader.wilayahPuskesmas,
                "noHp" to kader.noHp
            )
            firestore.collection("kader").document(kader.username).set(map, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to push kader to Firestore", e)
        }
    }

    suspend fun deleteKaderFromRemote(kader: Kader) {
        try {
            firestore.collection("kader").document(kader.username).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete kader from Firestore", e)
        }
    }

    /**
     * Seeds initial sample data into Firestore if Firestore is empty,
     * ensuring newly connected devices immediately receive full initial records.
     */
    suspend fun seedInitialDataIfEmpty() {
        try {
            val checkWarga = firestore.collection("warga").limit(1).get().await()
            if (checkWarga.isEmpty) {
                val localWarga = wargaDao.getAllWargaList()
                for (w in localWarga) {
                    syncWargaToRemote(w)
                }
            }

            val checkKader = firestore.collection("kader").limit(1).get().await()
            if (checkKader.isEmpty) {
                val localKader = kaderDao.getAllKaderList()
                for (k in localKader) {
                    syncKaderToRemote(k)
                }
            }

            val checkPem = firestore.collection("pemeriksaan").limit(1).get().await()
            if (checkPem.isEmpty) {
                val localPem = pemeriksaanDao.getAllPemeriksaanList()
                for (p in localPem) {
                    syncPemeriksaanToRemote(p)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Initial seed check failed (possibly offline)", e)
        }
    }

    suspend fun forceRefreshFromRemote() {
        try {
            // 1. Refresh Warga
            val snapWarga = firestore.collection("warga").get().await()
            val remoteWargaNiks = mutableSetOf<String>()
            for (doc in snapWarga.documents) {
                val data = doc.data ?: continue
                val nik = (data["nik"] as? String) ?: doc.id
                remoteWargaNiks.add(nik)
                val existing = wargaDao.getWargaByNik(nik)
                val w = Warga(
                    id = existing?.id ?: 0L,
                    nik = nik,
                    nama = (data["nama"] as? String) ?: "",
                    tanggalLahir = (data["tanggalLahir"] as? String) ?: "",
                    usia = ((data["usia"] as? Number)?.toInt()) ?: 0,
                    jenisKelamin = (data["jenisKelamin"] as? String) ?: "L",
                    alamat = (data["alamat"] as? String) ?: "",
                    noHp = (data["noHp"] as? String) ?: "",
                    golonganDarah = (data["golonganDarah"] as? String) ?: "-",
                    pekerjaan = (data["pekerjaan"] as? String) ?: "",
                    riwayatKeluargaPtm = (data["riwayatKeluargaPtm"] as? String) ?: "",
                    merokok = (data["merokok"] as? Boolean) ?: false,
                    tanggalDaftar = ((data["tanggalDaftar"] as? Number)?.toLong()) ?: System.currentTimeMillis()
                )
                if (existing == null) {
                    wargaDao.insert(w)
                } else {
                    wargaDao.update(w.copy(id = existing.id))
                }
            }
            if (remoteWargaNiks.isNotEmpty()) {
                val localAll = wargaDao.getAllWargaList()
                for (loc in localAll) {
                    if (!remoteWargaNiks.contains(loc.nik)) {
                        wargaDao.delete(loc)
                    }
                }
            }

            // 2. Refresh Pemeriksaan
            val snapPem = firestore.collection("pemeriksaan").get().await()
            val remotePemKeys = mutableSetOf<String>()
            for (doc in snapPem.documents) {
                val data = doc.data ?: continue
                val nik = (data["nik"] as? String) ?: ""
                val tanggal = (data["tanggal"] as? String) ?: ""
                if (nik.isBlank() || tanggal.isBlank()) continue
                remotePemKeys.add("${tanggal}_${nik}")

                val localWarga = wargaDao.getWargaByNik(nik)
                val p = Pemeriksaan(
                    id = 0L,
                    wargaId = localWarga?.id ?: 0L,
                    nik = nik,
                    namaWarga = (data["namaWarga"] as? String) ?: "",
                    jenisKelamin = (data["jenisKelamin"] as? String) ?: "L",
                    usia = ((data["usia"] as? Number)?.toInt()) ?: 0,
                    tanggal = tanggal,
                    bulanTahun = (data["bulanTahun"] as? String) ?: "",
                    waktu = (data["waktu"] as? String) ?: "",
                    beratBadan = ((data["beratBadan"] as? Number)?.toDouble()) ?: 0.0,
                    tinggiBadan = ((data["tinggiBadan"] as? Number)?.toDouble()) ?: 0.0,
                    imt = ((data["imt"] as? Number)?.toDouble()) ?: 0.0,
                    kategoriImt = (data["kategoriImt"] as? String) ?: "Normal",
                    lingkarPinggang = ((data["lingkarPinggang"] as? Number)?.toDouble()) ?: 0.0,
                    isObesitasSentral = (data["isObesitasSentral"] as? Boolean) ?: false,
                    sistolik = ((data["sistolik"] as? Number)?.toInt()) ?: 0,
                    diastolik = ((data["diastolik"] as? Number)?.toInt()) ?: 0,
                    kategoriTensi = (data["kategoriTensi"] as? String) ?: "Normal",
                    gulaDarah = ((data["gulaDarah"] as? Number)?.toDouble()) ?: 0.0,
                    jenisGulaDarah = (data["jenisGulaDarah"] as? String) ?: "Sewaktu (GDS)",
                    kategoriGula = (data["kategoriGula"] as? String) ?: "Normal",
                    kolesterol = ((data["kolesterol"] as? Number)?.toDouble()) ?: 0.0,
                    kategoriKolesterol = (data["kategoriKolesterol"] as? String) ?: "Normal",
                    asamUrat = ((data["asamUrat"] as? Number)?.toDouble()) ?: 0.0,
                    kategoriAsamUrat = (data["kategoriAsamUrat"] as? String) ?: "Normal",
                    merokok = (data["merokok"] as? Boolean) ?: false,
                    kurangAktivitasFisik = (data["kurangAktivitasFisik"] as? Boolean) ?: false,
                    kurangSayurBuah = (data["kurangSayurBuah"] as? Boolean) ?: false,
                    konsumsiAlkohol = (data["konsumsiAlkohol"] as? Boolean) ?: false,
                    catatanEdukasi = (data["catatanEdukasi"] as? String) ?: "",
                    rujukPuskesmas = (data["rujukPuskesmas"] as? Boolean) ?: false,
                    alasanRujukan = (data["alasanRujukan"] as? String) ?: "",
                    namaPemeriksa = (data["namaPemeriksa"] as? String) ?: "Kader Posbindu"
                )

                val existing = pemeriksaanDao.getPemeriksaanByTanggalAndNik(tanggal, nik)
                if (existing == null) {
                    pemeriksaanDao.insert(p)
                } else {
                    pemeriksaanDao.update(p.copy(id = existing.id))
                }
            }
            if (remotePemKeys.isNotEmpty()) {
                val localAllPem = pemeriksaanDao.getAllPemeriksaanList()
                for (loc in localAllPem) {
                    val key = "${loc.tanggal}_${loc.nik}"
                    if (!remotePemKeys.contains(key)) {
                        pemeriksaanDao.delete(loc)
                    }
                }
            }

            // 3. Refresh Kehadiran
            val snapKeh = firestore.collection("kehadiran").get().await()
            for (doc in snapKeh.documents) {
                val data = doc.data ?: continue
                val tanggal = (data["tanggal"] as? String) ?: ""
                val nik = (data["nik"] as? String) ?: ""
                if (tanggal.isBlank() || nik.isBlank()) continue

                val existing = kehadiranDao.getKehadiranByTanggalAndNik(tanggal, nik)
                val existingWarga = wargaDao.getWargaByNik(nik)
                val k = Kehadiran(
                    id = existing?.id ?: 0L,
                    wargaId = existingWarga?.id ?: 0L,
                    nik = nik,
                    namaWarga = (data["namaWarga"] as? String) ?: "",
                    jenisKelamin = (data["jenisKelamin"] as? String) ?: "L",
                    usia = ((data["usia"] as? Number)?.toInt()) ?: 0,
                    tanggal = tanggal,
                    jamHadir = (data["jamHadir"] as? String) ?: "08:00",
                    nomorAntrean = ((data["nomorAntrean"] as? Number)?.toInt()) ?: 1,
                    statusPemeriksaan = (data["statusPemeriksaan"] as? String) ?: "MENUNGGU",
                    pemeriksaanId = (data["pemeriksaanId"] as? Number)?.toLong()
                )
                if (existing == null) {
                    kehadiranDao.insert(k)
                } else {
                    kehadiranDao.update(k)
                }
            }

            seedInitialDataIfEmpty()
        } catch (e: Exception) {
            Log.e(TAG, "Force refresh failed", e)
        }
    }
}
