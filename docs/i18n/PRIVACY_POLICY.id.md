# Kebijakan Privasi — QuarterSet (Bahasa Indonesia)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontak:** maanindersinghsidhu@gmail.com  

## 1. Kepemilikan Data Local-First
QuarterSet menyimpan entri pendapatan 1099, pengurangan Schedule C, pengaturan luas lantai kantor rumah, dan log mil odometer secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Perhitungan pajak inti dan ekspor CSV bekerja 100% secara offline tanpa pembuatan akun dan tanpa pelacak iklan.

## 2. Tanpa Izin Sensitif
QuarterSet **tidak meminta izin lokasi latar belakang, kamera, kontak, atau penyimpanan**. Saat Anda secara opsional memilih foto struk untuk klasifikasi AI Pro, QuarterSet menggunakan Android Photo Picker (`PickVisualMedia`) sehingga hanya foto yang Anda pilih yang dibaca.

## 3. Cadangan Cloud Opsional & Klasifikasi AI (QuarterSet Pro)
- **Google Sign-In & Sinkronisasi Cloud Firestore Opsional**: Jika Anda memilih ikut serta melalui Pengaturan, catatan buku besar Anda disimpan di bawah jalur pengguna terisolasi Anda (`/users/{uid}/...`) di project Firebase kami (`fleet-03-maani`). Anda dapat keluar atau mengekspor/menghapus data kapan saja.
- **Pengklasifikasi Struk Gemini 2.5 Flash**: Hanya teks struk atau gambar yang Anda serahkan secara eksplisit untuk klasifikasi yang dikirim ke Firebase AI Logic.

## 4. Retensi & Penghapusan Data
Catatan lokal dihapus saat Anda menghapus entri atau menghapus instalasi aplikasi. Untuk meminta penghapusan catatan cadangan cloud opsional, email `maanindersinghsidhu@gmail.com`.
