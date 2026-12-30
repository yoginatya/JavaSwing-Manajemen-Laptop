package DatabaseAkses;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Koneksi {

    // localhost = komputer sendiri, 3306 = port MySQL, db_laptop = nama database
    private static final String URL ="jdbc:mysql://localhost:3306/db_laptop";

    private static final String USER = "root";   // username MySQL (bawaan XAMPP)
    private static final String PASSWORD = "";   // isi jika MySQL Anda memakai password

    private Koneksi() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}