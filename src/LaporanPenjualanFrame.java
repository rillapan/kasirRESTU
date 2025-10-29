import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LaporanPenjualanFrame extends JFrame {

    private JTable tabelLaporan;
    private JTextField txtTanggalAwal, txtTanggalAkhir;
    private JButton btnTampilkan;
    private JLabel lblTotalPendapatan; // Label untuk menampilkan total pendapatan

    public LaporanPenjualanFrame() {
        setTitle("Ijazah Mulyono");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Panel filter tanggal
        JPanel panelFilter = new JPanel();
        panelFilter.add(new JLabel("Tanggal Awal (YYYY-MM-DD):"));
        txtTanggalAwal = new JTextField(10);
        panelFilter.add(txtTanggalAwal);

        panelFilter.add(new JLabel("Tanggal Akhir (YYYY-MM-DD):"));
        txtTanggalAkhir = new JTextField(10);
        panelFilter.add(txtTanggalAkhir);

        btnTampilkan = new JButton("Tampilkan");
        panelFilter.add(btnTampilkan);

        // ✅ Tabel laporan dengan 8 kolom
        tabelLaporan = new JTable(new DefaultTableModel(
            new Object[]{"No. Transaksi", "Tanggal", "Total", "Bayar", "Kembalian", "Pelanggan", "Agen", "Pelayan"}, 0
        ));
        JScrollPane scrollPane = new JScrollPane(tabelLaporan);

        // Label total pendapatan
        lblTotalPendapatan = new JLabel("Total Pendapatan: 0");
        lblTotalPendapatan.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotalPendapatan.setHorizontalAlignment(SwingConstants.RIGHT);

        // Layout
        add(panelFilter, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(lblTotalPendapatan, BorderLayout.SOUTH);

        // Event tombol tampilkan
        btnTampilkan.addActionListener(e -> tampilkanLaporan());
    }

    private void tampilkanLaporan() {
        String tglAwal = txtTanggalAwal.getText().trim();
        String tglAkhir = txtTanggalAkhir.getText().trim();

        DefaultTableModel model = (DefaultTableModel) tabelLaporan.getModel();
        model.setRowCount(0); // clear tabel

        double totalPendapatan = 0; // variabel untuk menjumlahkan semua total transaksi

        try (Connection conn = DatabaseConnection.getConnection()) {

            String sql = "SELECT id_transaksi, tgl, total, bayar, kembalian, pelanggan, agen, pelayan " +
                         "FROM transactions " +
                         "WHERE tgl BETWEEN ? AND ? " +
                         "ORDER BY tgl ASC";

            PreparedStatement ps = conn.prepareStatement(sql);
           ps.setTimestamp(1, java.sql.Timestamp.valueOf(tglAwal + " 00:00:00"));
ps.setTimestamp(2, java.sql.Timestamp.valueOf(tglAkhir + " 23:59:59"));


            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_transaksi"),
                    rs.getDate("tgl"),
                    rs.getDouble("total"),
                    rs.getDouble("bayar"),
                    rs.getDouble("kembalian"),
                    rs.getString("pelanggan"),
                    rs.getString("agen"),
                    rs.getString("pelayan")
                };
                model.addRow(row);

                // Tambah ke total pendapatan
                totalPendapatan += rs.getDouble("total");
            }

            // Update label total pendapatan
            lblTotalPendapatan.setText("Total Pendapatan: " + totalPendapatan);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LaporanPenjualanFrame().setVisible(true);
        });
    }
}
