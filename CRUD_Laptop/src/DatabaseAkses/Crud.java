package DatabaseAkses;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Crud {

    // READ: mengambil semua data atau mencari berdasarkan kode/nama laptop.
    public List<Laptop> findAll(String keyword) throws SQLException {
        String sql = "SELECT kode_laptop, nama_laptop, harga FROM laptop " +
                     "WHERE kode_laptop LIKE ? OR nama_laptop LIKE ? ORDER BY kode_laptop";
        List<Laptop> data = new ArrayList<>();

        // try-with-resources menutup koneksi, statement, dan result set otomatis.
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            // Tanda % memungkinkan pencarian sebagian teks.
            String key = "%" + keyword.trim() + "%";
            ps.setString(1, key);
            ps.setString(2, key);

            // executeQuery digunakan untuk SELECT karena hasilnya berupa ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Setiap record hasil query diubah menjadi objek Laptop.
                    data.add(new Laptop(rs.getString("kode_laptop"),
                            rs.getString("nama_laptop"), rs.getLong("harga")));
                }
            }
        }
        return data;
    }

    // CREATE: menambahkan satu data laptop baru.
    public void insert(Laptop laptop) throws SQLException {
        String sql = "INSERT INTO laptop (kode_laptop, nama_laptop, harga) VALUES (?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            // Mengisi tanda ? dengan nilai dari objek Laptop.
            ps.setString(1, laptop.getKode());
            ps.setString(2, laptop.getNama());
            ps.setLong(3, laptop.getHarga());
            ps.executeUpdate(); // executeUpdate dipakai untuk INSERT/UPDATE/DELETE.
        }
    }

    // UPDATE: mengubah nama dan harga berdasarkan kode laptop.
    public void update(Laptop laptop) throws SQLException {
        String sql = "UPDATE laptop SET nama_laptop = ?, harga = ? WHERE kode_laptop = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, laptop.getNama());
            ps.setLong(2, laptop.getHarga());
            ps.setString(3, laptop.getKode());

            // Jika 0 baris berubah, berarti kode laptop tidak ditemukan.
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data dengan kode tersebut tidak ditemukan.");
            }
        }
    }

    // DELETE: menghapus data berdasarkan kode laptop sebagai primary key.
    public void delete(String kode) throws SQLException {
        String sql = "DELETE FROM laptop WHERE kode_laptop = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data dengan kode tersebut tidak ditemukan.");
            }
        }
    }

    // Menghitung jumlah seluruh record untuk label jumlah data pada GUI.
    public int count() throws SQLException {
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM laptop")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
