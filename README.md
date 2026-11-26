# Toko Kopi - Java Thread & Database

## Deskripsi

- **Admin**: menambah dan melihat daftar menu kopi.
- **Pelanggan**: melihat daftar menu kopi secara *real-time* (auto-sync) dan melakukan checkout.

## Penjelasan Kode

- `Koneksi.java`: membuat koneksi ke database `toko_kopi` menggunakan driver MySQL Connector/J.
- `Barang.java`: kelas model/entitas menu kopi (`id`, `nama`, `harga`, `stok`).
- `BarangDAO.java`: berisi `getAllBarang`, `tambahBarang`, dan `beliBarang` memakai `PreparedStatement` dan `ResultSet`. Method `beliBarang` memakai transaction (`commit` dan `rollback`) serta keyword `synchronized` untuk menjaga keamanan data saat diakses bersamaan.
- `AutoRefreshThread.java`: *background thread* (`Runnable`) yang memperbarui tampilan katalog pelanggan secara berkala setiap 3 detik menggunakan `SwingUtilities.invokeLater(...)`.
- `HalamanAdmin.java` dan `HalamanPelanggan.java`: tampilan GUI Java Swing. Proses database dijalankan di *thread* terpisah (`SwingWorker` & `Thread`) supaya GUI tidak *hang*.

### Alur Proses Thread

1. Saat tombol diklik atau data dimuat, label status diperbarui (misalnya `"Status: Menyimpan ke database..."` atau `"Memproses transaksi..."`).
2. Proses database dijalankan di *background thread* (`doInBackground()` / `new Thread(...)`).
3. Setelah selesai, pembaruan UI dilakukan di Event Dispatch Thread (`done()` / `SwingUtilities.invokeLater(...)`) untuk mengubah label hasil dan memperbarui tabel.

Contoh implementasi:

```java
new SwingWorker<Void, Void>() {
    @Override
    protected Void doInBackground() throws Exception {
        // proses database (dao.tambahBarang)
        dao.tambahBarang(new Barang(nama, harga, stok));
        return null;
    }

    @Override
    protected void done() {
        // update UI di Event Dispatch Thread
        lblStatus.setText("Status: Menu kopi berhasil ditambahkan!");
        muatDataAsync();
    }
}.execute();
```

## Screenshot

### 1. Halaman Awal

![Halaman Awal](image.png)

### 2. Menu Admin

![Menu Admin](image-1.png)

### 3. Tambah Barang

![Tambah Barang](image-2.png)

### 4. Halaman Pelanggan

![Halaman Pelanggan](image-3.png)

### 5. Checkout Barang

![Checkout Barang](image-4.png)

### 6. Database

![Database](image-5.png)