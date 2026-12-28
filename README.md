# Sistem Kasir Warung — Frontend (Java Swing REST Client)

Lanjutan proyek GUI **Modul 8** yang telah dimodifikasi menjadi **pure Frontend** untuk **Modul 15: Tugas COTS**.

Aplikasi ini tidak lagi mengakses database MySQL atau menggunakan JDBC secara langsung (`Database.java` dan `mysql-connector-j` telah dihapus). Seluruh operasi CRUD berkomunikasi ke **Backend Spring Boot** (`SistemKasirWarung-Backend`) melalui REST API menggunakan `java.net.http.HttpClient`.

## Perubahan Utama dari Modul 8

- Menghapus `model/Database.java` dan dependency `mysql-connector-j`.
- Menambahkan `config/ApiConfig.java` (base URL via system property/env var `API_BASE_URL`, default `http://localhost:8080/api/barang`).
- Menambahkan `exception/ApiException.java` untuk membawa kode status dan pesan error dari Backend.
- Merefaktor `service/BarangService.java` (tetap mengimplementasikan `IBarangService` sesuai prinsip DIP) agar menggunakan `java.net.http.HttpClient` + Jackson.
- Memperbarui `controller/BarangController.java` agar mengecek keberadaan ID lewat `GET /api/barang/{id}` serta menampilkan pesan error API dengan aman.
- Memperbaiki `pom.xml` (`maven.compiler.release` = `25`, `exec.mainClass` = `main.Main`).

## Prasyarat

- Java 25
- Maven 3.9+
- Backend `SistemKasirWarung-Backend` sudah berjalan (default `http://localhost:8080`)

## Cara Menjalankan

1. Jalankan Backend Spring Boot terlebih dahulu.
2. Jalankan Frontend dari folder root proyek:
   ```powershell
   mvn compile exec:java
   ```
   Untuk mengarahkan ke alamat Backend lain:
   ```powershell
   $env:API_BASE_URL="http://localhost:8080/api/barang"
   mvn compile exec:java
   ```
