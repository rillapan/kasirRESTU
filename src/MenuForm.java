import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class MenuForm extends javax.swing.JFrame {

    private Kasir10 kasirForm; // referensi ke Kasir10
    private Connection conn;

    public MenuForm(Kasir10 kasirForm) {
        this.kasirForm = kasirForm;
        initComponents();
        conn = DatabaseConnection.getConnection(); // pakai koneksi dari file DatabaseConnection
        loadMenu();
    }

    private void loadMenu() {
        DefaultTableModel model = (DefaultTableModel) tblMenu.getModel();
        model.setRowCount(0);
        try {
            String sql = "SELECT kode_menu, nama_menu, harga, satuan FROM menu";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("kode_menu"),
                    rs.getString("nama_menu"),
                    rs.getDouble("harga"),
                    rs.getString("satuan")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load menu: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblMenu = new javax.swing.JTable();
        btnPilih = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Daftar Menu");

        tblMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] { "Kode", "Nama Menu", "Harga", "Satuan" }
        ));
        jScrollPane1.setViewportView(tblMenu);

        btnPilih.setText("Pilih Menu");
        btnPilih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPilihActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(200, 200, 200)
                .addComponent(btnPilih)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnPilih)
                .addGap(0, 16, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }

    private void btnPilihActionPerformed(java.awt.event.ActionEvent evt) {
    int row = tblMenu.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Pilih menu dulu!");
        return;
    }

    String kode = tblMenu.getValueAt(row, 0).toString();
    String nama = tblMenu.getValueAt(row, 1).toString();
    double harga = Double.parseDouble(tblMenu.getValueAt(row, 2).toString());
    String satuan = tblMenu.getValueAt(row, 3).toString();

    if (kasirForm != null) {
        // panggil method yang sekarang ada di Kasir10
        kasirForm.tambahItemMenu(kode, nama, 1, satuan, harga);
    } else {
        // fallback saat mengeksekusi MenuForm sendiri (untuk testing)
        JOptionPane.showMessageDialog(this, "Kasir form kosong. Jalankan MenuForm dari Kasir10 agar item ditambahkan ke tabel.");
    }

    this.dispose();
}


    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MenuForm(null).setVisible(true);
            }
        });
    }

    // Variables declaration
    private javax.swing.JButton btnPilih;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblMenu;
    // End of variables declaration
}
