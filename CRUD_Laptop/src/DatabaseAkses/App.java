package DatabaseAkses;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

/** Tampilan utama dengan NULL LAYOUT; data diambil dari MySQL lewat class Crud. */
public class App extends JFrame {

    private final Crud dao = new Crud();                        
    private final ArrayList<Laptop> tampil = new ArrayList<>(); 

    private JTextField txtKode, txtNama, txtHarga, txtCari;
    private JTable tabel;
    private DefaultTableModel model;
    private JLabel lblJumlah, lblStatus;

    public App() {
        super("Manajemen Data Laptop - DLaptop (DLaptop) - Java Swing");

        JPanel root = new JPanel(null); // NULL LAYOUT
        root.setPreferredSize(new Dimension(900, 420));
        setContentPane(root);

        // ===== Panel kiri: input =====
        JPanel kiri = buatPanel("Input Data Laptop");
        kiri.setBounds(15, 45, 425, 360);
        root.add(kiri);

        buatLabel(kiri, "Kode Laptop", 18, 40);
        txtKode = buatField(kiri, 65);
        buatLabel(kiri, "Nama Laptop", 18, 117);
        txtNama = buatField(kiri, 142);
        buatLabel(kiri, "Harga (Rp)", 18, 194);
        txtHarga = buatField(kiri, 219);

        JButton btnSimpan = buatButton(kiri, "Simpan", 18);
        JButton btnUbah = buatButton(kiri, "Ubah", 117);
        JButton btnHapus = buatButton(kiri, "Hapus", 216);
        JButton btnReset = buatButton(kiri, "Reset", 315);

        // ===== Panel kanan: daftar =====
        JPanel kanan = buatPanel("Daftar Data Laptop");
        kanan.setBounds(460, 45, 425, 360);
        root.add(kanan);

        txtCari = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) { // teks placeholder
                    g.setColor(Color.GRAY);
                    g.drawString("Cari Laptop...", getInsets().left, 20);
                }
            }
        };
        txtCari.setBounds(13, 30, 399, 30);
        kanan.add(txtCari);

        model = new DefaultTableModel(new String[]{"No.", "Kode", "Nama Laptop", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        tabel.setRowHeight(27);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);

        int[] lebar = {42, 72, 161, 122};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        tabel.getColumnModel().getColumn(0).setCellRenderer(tengah);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBounds(13, 73, 399, 245);
        kanan.add(scroll);

        lblJumlah = new JLabel();
        lblJumlah.setBounds(13, 327, 250, 22);
        kanan.add(lblJumlah);

        lblStatus = new JLabel("Status: Siap", SwingConstants.RIGHT);
        lblStatus.setBounds(212, 327, 200, 22);
        kanan.add(lblStatus);

        // ===== Event =====
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> {
            bersihkan();
            txtCari.setText("");
            refreshTabel();
            lblStatus.setText("Status: Siap");
        });

        // klik baris tabel -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) {
                Laptop l = tampil.get(baris);
                txtKode.setText(l.getKode());
                txtNama.setText(l.getNama());
                txtHarga.setText(ribuan(l.getHarga()));
                txtKode.setEditable(false); // kode = primary key
            }
        });

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTabel(); }
            public void removeUpdate(DocumentEvent e) { refreshTabel(); }
            public void changedUpdate(DocumentEvent e) { refreshTabel(); }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        refreshTabel(); 
    }

    // ===== Method bantu tampilan =====
    private JPanel buatPanel(String judul) {
        JPanel p = new JPanel(null);
        p.setBorder(BorderFactory.createTitledBorder(null, judul, 0, 0,
                new Font("SansSerif", Font.BOLD, 15)));
        return p;
    }

    private void buatLabel(JPanel p, String teks, int x, int y) {
        JLabel l = new JLabel(teks);
        l.setBounds(x, y, 200, 20);
        p.add(l);
    }

    private JTextField buatField(JPanel p, int y) {
        JTextField t = new JTextField();
        t.setBounds(18, y, 389, 30);
        p.add(t);
        return t;
    }

    private JButton buatButton(JPanel p, String teks, int x) {
        JButton b = new JButton(teks);
        b.setBounds(x, 286, 92, 30);
        p.add(b);
        return b;
    }

    // ===== Proses data =====
    private void simpan() {
        Laptop baru = bacaForm();
        if (baru == null) return;
        if (tabel.getSelectedRow() >= 0) {
            pesan("Tekan Reset dulu untuk menambah data baru.");
            return;
        }
        try {
            dao.insert(baru);
            selesai("Data disimpan");
        } catch (SQLException ex) {
            pesan("Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void ubah() {
        if (terpilih() == null) return;
        Laptop baru = bacaForm();
        if (baru == null) return;
        try {
            dao.update(baru);
            selesai("Data diubah");
        } catch (SQLException ex) {
            pesan("Gagal mengubah: " + ex.getMessage());
        }
    }

    private void hapus() {
        Laptop l = terpilih();
        if (l == null) return;
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus " + l.getNama() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try {
                dao.delete(l.getKode());
                selesai("Data dihapus");
            } catch (SQLException ex) {
                pesan("Gagal menghapus: " + ex.getMessage());
            }
        }
    }

    private Laptop terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih dulu data pada tabel.");
            return null;
        }
        return tampil.get(baris);
    }

    // validasi input dari form
    private Laptop bacaForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || harga.isEmpty()) {
            pesan("Semua data harus diisi.");
            return null;
        }
        // boleh 18500000 atau 18.500.000
        if (!harga.matches("\\d{1,12}|\\d{1,3}(\\.\\d{3}){1,3}")) {
            pesan("Harga harus angka, contoh: 18.500.000");
            return null;
        }
        return new Laptop(kode, nama, Long.parseLong(harga.replace(".", "")));
    }

    private void refreshTabel() {
        try {
            List<Laptop> data = dao.findAll(txtCari.getText());
            tampil.clear();
            model.setRowCount(0);
            for (Laptop l : data) {
                tampil.add(l);
                model.addRow(new Object[]{tampil.size(), l.getKode(), l.getNama(),
                        "Rp " + ribuan(l.getHarga())});
            }
            lblJumlah.setText("Jumlah Data: " + dao.count() + " Laptop");
            lblStatus.setText("Status: Siap");
        } catch (SQLException ex) {
            lblStatus.setText("Status: Database gagal");
            if (txtCari.getText().isEmpty()) {
                pesan("Database gagal diakses: " + ex.getMessage());
            }
        }
    }

    private void selesai(String status) {
        refreshTabel();
        bersihkan();
        lblStatus.setText("Status: " + status);
    }

    private void bersihkan() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        txtHarga.setText("");
        tabel.clearSelection();
        txtKode.requestFocus();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }

    private static String ribuan(long angka) {
        return String.format("%,d", angka).replaceAll("[^0-9]", ".");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // pakai tampilan bawaan Java
            }
            new App().setVisible(true);
        });
    }
}
