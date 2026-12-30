# CRUD Data Laptop - Java Swing

Struktur folder dibuat mengikuti contoh: `bin`, `lib`, dan `src/DatabaseAkses`.
Pastikan MySQL (misalnya dari XAMPP) sudah berjalan sebelum program dibuka.
Aplikasi ini memakai Java Swing dengan **Null Layout** dan database MySQL.

## Isi folder
- `src/DatabaseAkses/App.java` — tampilan aplikasi Swing.
- `src/DatabaseAkses/Crud.java` — operasi CRUD ke tabel laptop.
- `src/DatabaseAkses/Koneksi.java` — koneksi JDBC ke MySQL.
- `src/DatabaseAkses/Laptop.java` — model/objek data laptop.
- `bin/` — hasil kompilasi `.class`.
- `lib/` — tempat file MySQL Connector/J.
- `database.sql` — membuat database dan tabel beserta data contoh.

## Menyiapkan library
Letakkan file `mysql-connector-j-9.7.0.jar` ke folder `lib`. File JAR tidak disertakan dalam paket ini, jadi salin dari library yang sudah kamu miliki atau unduh dari situs resmi MySQL.

`gson-2.10.1.jar` tidak diperlukan oleh project ini karena kode tidak menggunakan Gson.

## Menjalankan di Windows
1. Jalankan isi `database.sql` melalui MySQL/phpMyAdmin.
2. Pastikan konfigurasi user/password MySQL di `Koneksi.java` sesuai.
3. Buka terminal pada folder project.
4. Kompilasi:

```powershell
javac -cp "lib/*" -d bin src/DatabaseAkses/*.java
```

5. Jalankan:

```powershell
java -cp "bin;lib/*" DatabaseAkses.App
```

Jika memakai VS Code, pastikan Java Extension Pack terpasang dan folder project dibuka sebagai satu folder.
