import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class admin extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, JPanel> panelMap = new HashMap<>();

    public admin() {
        setTitle("Halaman Admin");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== MENU BAR =====
        JMenuBar menuBar = new JMenuBar();

        // Menu Master
        JMenu menuMaster = new JMenu("Master Data");
        JMenuItem itemProduk = new JMenuItem("Kelola Produk/Menu");
        JMenuItem itemMember = new JMenuItem("Kelola Member");
        JMenuItem itemUser = new JMenuItem("Kelola User");
        menuMaster.add(itemProduk);
        menuMaster.add(itemMember);
        menuMaster.add(itemUser);

        // Menu Laporan
        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem itemPenjualan = new JMenuItem("Laporan Penjualan");
        JMenuItem itemStok = new JMenuItem("Laporan Stok");
        JMenuItem itemKeuangan = new JMenuItem("Laporan Keuangan"); // Ditambahkan
        menuLaporan.add(itemPenjualan);
        menuLaporan.add(itemStok);
        menuLaporan.add(itemKeuangan); // Ditambahkan

        // Menu Setting
        JMenu menuSetting = new JMenu("Pengaturan");
        JMenuItem itemPajak = new JMenuItem("Atur Pajak/Service");
        menuSetting.add(itemPajak);

        menuBar.add(menuMaster);
        menuBar.add(menuLaporan);
        menuBar.add(menuSetting);
        setJMenuBar(menuBar);
        
        
        

        // ===== CONTENT AREA =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Panel default (welcome)
        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel lblWelcome = new JLabel("Selamat datang Admin!", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        welcomePanel.add(lblWelcome, BorderLayout.CENTER);

        // buat instance panel
        ProdukPanel produkPanel = new ProdukPanel();
        MemberPanel memberPanel = new MemberPanel();
        UserPanel userPanel = new UserPanel();
        LaporanPenjualanPanel penjualanPanel = new LaporanPenjualanPanel();
        LaporanStokPanel stokPanel = new LaporanStokPanel();
        LaporanKeuanganPanel keuanganPanel = new LaporanKeuanganPanel();
        SettingPanel settingPanel = new SettingPanel();// Ditambahkan

        // masukkan ke contentPanel
        contentPanel.add(welcomePanel, "welcome");
        contentPanel.add(produkPanel, "produk");
        contentPanel.add(memberPanel, "member");
        contentPanel.add(userPanel, "user");
        contentPanel.add(penjualanPanel, "laporanPenjualan");
        contentPanel.add(stokPanel, "laporanStok");
        contentPanel.add(keuanganPanel, "laporanKeuangan"); 
        contentPanel.add(settingPanel, "setting");// Ditambahkan

        // simpan ke map
        panelMap.put("produk", produkPanel);
        panelMap.put("member", memberPanel);
        panelMap.put("user", userPanel);
        panelMap.put("laporanPenjualan", penjualanPanel);
        panelMap.put("laporanStok", stokPanel);
        panelMap.put("laporanKeuangan", keuanganPanel);
        panelMap.put("setting", settingPanel);// Ditambahkan

        add(contentPanel, BorderLayout.CENTER);

        // ===== EVENT HANDLER MENU =====
        itemProduk.addActionListener(e -> {
            produkPanel.loadData();
            cardLayout.show(contentPanel, "produk");
        });
        itemMember.addActionListener(e -> {
            memberPanel.loadData();
            cardLayout.show(contentPanel, "member");
        });
        itemUser.addActionListener(e -> {
            userPanel.loadData();
            cardLayout.show(contentPanel, "user");
        });
        itemPenjualan.addActionListener(e -> {
            penjualanPanel.loadData();
            cardLayout.show(contentPanel, "laporanPenjualan");
        });
        itemStok.addActionListener(e -> {
            stokPanel.loadData();
            cardLayout.show(contentPanel, "laporanStok");
        });
        itemKeuangan.addActionListener(e -> { // Ditambahkan
            keuanganPanel.loadData();
            cardLayout.show(contentPanel, "laporanKeuangan");
        });
        itemPajak.addActionListener(e -> {
    cardLayout.show(contentPanel, "setting"); // <- ini baru jalan normal
});
    }
    

    // ================= PANEL PRODUK =================
    class ProdukPanel extends JPanel {
        private JTable table;
        private DefaultTableModel model;

        public ProdukPanel() {
            setLayout(new BorderLayout());
            model = new DefaultTableModel(
                    new Object[]{"Kode Menu", "Nama Menu", "Harga", "Satuan", "Supplier", "Jenis Kopi", "Biji Kopi (gram)", "Stok (cangkir)"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // Membuat tabel tidak bisa diedit langsung
                }
            };
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel panelBtn = new JPanel();
            JButton btnTambah = new JButton("Tambah");
            JButton btnEdit = new JButton("Edit");
            JButton btnHapus = new JButton("Hapus");
            panelBtn.add(btnTambah);
            panelBtn.add(btnEdit);
            panelBtn.add(btnHapus);
            add(panelBtn, BorderLayout.SOUTH);

            btnTambah.addActionListener(e -> tambahMenu());
            btnEdit.addActionListener(e -> editMenu());
            btnHapus.addActionListener(e -> hapusMenu());

            // load awal
            loadData();
        }

        public void loadData() {
            model.setRowCount(0);
            String sql = "SELECT kode_menu, nama_menu, harga, satuan, supplier, jenis_kopi, biji_kopi_gram, FLOOR(biji_kopi_gram/10) AS stok FROM menu ORDER BY kode_menu ASC";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("kode_menu"),
                            rs.getString("nama_menu"),
                            rs.getDouble("harga"),
                            rs.getString("satuan"),
                            rs.getString("supplier"),
                            rs.getString("jenis_kopi"),
                            rs.getInt("biji_kopi_gram"),
                            rs.getInt("stok")
                    });
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal load menu: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void tambahMenu() {
            try {
                String kode = JOptionPane.showInputDialog(this, "Kode Menu:");
                if (kode == null || kode.trim().isEmpty()) return;
                
                String nama = JOptionPane.showInputDialog(this, "Nama Menu:");
                if (nama == null || nama.trim().isEmpty()) return;
                
                String hargaStr = JOptionPane.showInputDialog(this, "Harga:");
                if (hargaStr == null) return;
                double harga = Double.parseDouble(hargaStr);
                
                String satuan = JOptionPane.showInputDialog(this, "Satuan:");
                if (satuan == null || satuan.trim().isEmpty()) return;
                
                String supplier = JOptionPane.showInputDialog(this, "Supplier:");
                if (supplier == null || supplier.trim().isEmpty()) return;
                
                String[] jenisKopiOptions = {"Robusta", "Arabika", "Liberika"};
                String jenisKopi = (String) JOptionPane.showInputDialog(this, 
                    "Pilih Jenis Kopi:", "Jenis Kopi",
                    JOptionPane.QUESTION_MESSAGE, null, jenisKopiOptions, jenisKopiOptions[0]);
                if (jenisKopi == null) return;
                
                String bijiKopiStr = JOptionPane.showInputDialog(this, "Biji Kopi (gram):");
                if (bijiKopiStr == null) return;
                int bijiKopi = Integer.parseInt(bijiKopiStr);

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "INSERT INTO menu(kode_menu, nama_menu, harga, satuan, supplier, jenis_kopi, biji_kopi_gram) VALUES (?,?,?,?,?,?,?)")) {
                    ps.setString(1, kode);
                    ps.setString(2, nama);
                    ps.setDouble(3, harga);
                    ps.setString(4, satuan);
                    ps.setString(5, supplier);
                    ps.setString(6, jenisKopi);
                    ps.setInt(7, bijiKopi);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan!");
                    loadData();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Input angka tidak valid: " + nfe.getMessage());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah menu: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void editMenu() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu dulu!");
                return;
            }
            String kode = model.getValueAt(row, 0).toString();

            try {
                String nama = JOptionPane.showInputDialog(this, "Nama Menu:", model.getValueAt(row, 1));
                if (nama == null || nama.trim().isEmpty()) return;
                
                String hargaStr = JOptionPane.showInputDialog(this, "Harga:", model.getValueAt(row, 2).toString());
                if (hargaStr == null) return;
                double harga = Double.parseDouble(hargaStr);
                
                String satuan = JOptionPane.showInputDialog(this, "Satuan:", model.getValueAt(row, 3));
                if (satuan == null || satuan.trim().isEmpty()) return;
                
                String supplier = JOptionPane.showInputDialog(this, "Supplier:", model.getValueAt(row, 4));
                if (supplier == null || supplier.trim().isEmpty()) return;
                
                String[] jenisKopiOptions = {"Robusta", "Arabika", "Liberika"};
                String currentJenisKopi = model.getValueAt(row, 5).toString();
                String jenisKopi = (String) JOptionPane.showInputDialog(this, 
                    "Pilih Jenis Kopi:", "Jenis Kopi",
                    JOptionPane.QUESTION_MESSAGE, null, jenisKopiOptions, currentJenisKopi);
                if (jenisKopi == null) return;
                
                String bijiKopiStr = JOptionPane.showInputDialog(this, "Biji Kopi (gram):", model.getValueAt(row, 6).toString());
                if (bijiKopiStr == null) return;
                int bijiKopi = Integer.parseInt(bijiKopiStr);

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(
                             "UPDATE menu SET nama_menu=?, harga=?, satuan=?, supplier=?, jenis_kopi=?, biji_kopi_gram=? WHERE kode_menu=?")) {
                    ps.setString(1, nama);
                    ps.setDouble(2, harga);
                    ps.setString(3, satuan);
                    ps.setString(4, supplier);
                    ps.setString(5, jenisKopi);
                    ps.setInt(6, bijiKopi);
                    ps.setString(7, kode);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Menu berhasil diupdate!");
                    loadData();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Input angka tidak valid: " + nfe.getMessage());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal update menu: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void hapusMenu() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu dulu!");
                return;
            }
            String kode = model.getValueAt(row, 0).toString();

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM menu WHERE kode_menu=?")) {
                    ps.setString(1, kode);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!");
                    loadData();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal hapus menu: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
    }

    // ================= PANEL MEMBER =================
   



class MemberPanel extends JPanel {

    private JTextField txtId, txtNama, txtNoHp, txtAlamat;
    private JComboBox<String> cmbLevel;
    private JTable table;
    private DefaultTableModel model;

    public MemberPanel() {
        setLayout(new BorderLayout());

        // Panel Input
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        inputPanel.add(new JLabel("ID Member:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        inputPanel.add(txtId);

        inputPanel.add(new JLabel("Nama:"));
        txtNama = new JTextField();
        inputPanel.add(txtNama);

        inputPanel.add(new JLabel("No HP:"));
        txtNoHp = new JTextField();
        inputPanel.add(txtNoHp);

        inputPanel.add(new JLabel("Alamat:"));
        txtAlamat = new JTextField();
        inputPanel.add(txtAlamat);

        inputPanel.add(new JLabel("Level:"));
        cmbLevel = new JComboBox<>(new String[]{"Umum", "Member",});
        inputPanel.add(cmbLevel);

        add(inputPanel, BorderLayout.NORTH);

        // Tabel
        model = new DefaultTableModel(new String[]{"ID", "Nama", "No HP", "Alamat", "Level", "Tanggal Daftar"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Tombol
        JPanel buttonPanel = new JPanel();
        JButton btnTambah = new JButton("Tambah");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnRefresh = new JButton("Refresh");

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnRefresh);

        add(buttonPanel, BorderLayout.SOUTH);

        // Event Tombol
        btnTambah.addActionListener(e -> simpanMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnHapus.addActionListener(e -> deleteMember());
        btnRefresh.addActionListener(e -> loadData());

        // Event klik tabel
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtId.setText(model.getValueAt(row, 0).toString());
                    txtNama.setText(model.getValueAt(row, 1).toString());
                    txtNoHp.setText(model.getValueAt(row, 2).toString());
                    txtAlamat.setText(model.getValueAt(row, 3).toString());
                    cmbLevel.setSelectedItem(model.getValueAt(row, 4).toString());
                }
            }
        });

        // Load data awal
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement()) {

            String sql = "SELECT id_member, nama, no_hp, alamat, level, tanggal_daftar FROM member ORDER BY id_member";
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id_member"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("alamat"),
                        rs.getString("level"),
                        rs.getTimestamp("tanggal_daftar")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error load data: " + ex.getMessage());
        }
    }

    private void simpanMember() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO member (nama, no_hp, alamat, level) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtNama.getText());
            pst.setString(2, txtNoHp.getText());
            pst.setString(3, txtAlamat.getText());
            pst.setString(4, (String) cmbLevel.getSelectedItem());

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Member berhasil ditambahkan!");
            loadData();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error tambah member: " + ex.getMessage());
        }
    }

    private void updateMember() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang mau diupdate!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE member SET nama=?, no_hp=?, alamat=?, level=? WHERE id_member=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtNama.getText());
            pst.setString(2, txtNoHp.getText());
            pst.setString(3, txtAlamat.getText());
            pst.setString(4, (String) cmbLevel.getSelectedItem());
            pst.setInt(5, Integer.parseInt(txtId.getText()));

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Member berhasil diupdate!");
            loadData();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error update member: " + ex.getMessage());
        }
    }

    private void deleteMember() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang mau dihapus!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM member WHERE id_member=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, Integer.parseInt(txtId.getText()));

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Member berhasil dihapus!");
            loadData();
            clearForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error hapus member: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        cmbLevel.setSelectedIndex(0);
    }
}


    // ================= PANEL USER =================
    class UserPanel extends JPanel {
        private JTable table;
        private DefaultTableModel model;

        public UserPanel() {
            setLayout(new BorderLayout());
            model = new DefaultTableModel(
                    new Object[]{"ID", "Username", "Password", "Role"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel panelBtn = new JPanel();
            JButton btnTambah = new JButton("Tambah");
            JButton btnEdit = new JButton("Edit");
            JButton btnHapus = new JButton("Hapus");
            panelBtn.add(btnTambah);
            panelBtn.add(btnEdit);
            panelBtn.add(btnHapus);
            add(panelBtn, BorderLayout.SOUTH);

            btnTambah.addActionListener(e -> tambahUser());
            btnEdit.addActionListener(e -> editUser());
            btnHapus.addActionListener(e -> hapusUser());

            loadData();
        }

        public void loadData() {
            model.setRowCount(0);
            String sql = "SELECT id, username, password, role FROM users ORDER BY id ASC";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal load users: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void tambahUser() {
            String username = JOptionPane.showInputDialog(this, "Username:");
            if (username == null || username.trim().isEmpty()) return;
            
            String password = JOptionPane.showInputDialog(this, "Password:");
            if (password == null || password.trim().isEmpty()) return;

            String[] roles = {"admin", "kasir", "manager"};
            String role = (String) JOptionPane.showInputDialog(
                    this, "Pilih Role:", "Role User",
                    JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
            if (role == null) return;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO users(username, password, role) VALUES (?,?,?)")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!");
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah user: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void editUser() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih user dulu!");
                return;
            }
            int id = (int) model.getValueAt(row, 0);

            String username = JOptionPane.showInputDialog(this, "Username:", model.getValueAt(row, 1));
            if (username == null || username.trim().isEmpty()) return;
            
            String password = JOptionPane.showInputDialog(this, "Password:", model.getValueAt(row, 2));
            if (password == null || password.trim().isEmpty()) return;

            String[] roles = {"admin", "kasir", "manager"};
            String currentRole = model.getValueAt(row, 3).toString();
            String role = (String) JOptionPane.showInputDialog(
                    this, "Pilih Role:", "Role User",
                    JOptionPane.QUESTION_MESSAGE, null, roles, currentRole);
            if (role == null) return;

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE users SET username=?, password=?, role=? WHERE id=?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);
                ps.setInt(4, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User berhasil diupdate!");
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal update user: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void hapusUser() {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih user dulu!");
                return;
            }
            int id = (int) model.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus user?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "User berhasil dihapus!");
                    loadData();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal hapus user: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
    }

    // ================= PANEL LAPORAN PENJUALAN =================
    class LaporanPenjualanPanel extends JPanel {
        private JTable table;
        private DefaultTableModel model;
        private JLabel lblTotal;

        public LaporanPenjualanPanel() {
            setLayout(new BorderLayout());
            model = new DefaultTableModel(
                    new Object[]{"ID", "No Transaksi", "Tanggal", "User ID", "Total", "Bayar", "Kembalian", "Pelanggan", "Agen", "Pelayan"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);
            
            lblTotal = new JLabel("Total Pendapatan: Rp 0");
            lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
            add(lblTotal, BorderLayout.SOUTH);
        }

        public void loadData() {
            model.setRowCount(0);
            double totalPendapatan = 0;
            String sql = "SELECT id_transaksi, no_transaksi, tgl, id_user, total, bayar, kembalian, pelanggan, agen, pelayan FROM transactions ORDER BY id_transaksi DESC";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id_transaksi"),
                            rs.getString("no_transaksi"),
                            rs.getTimestamp("tgl"),
                            rs.getInt("id_user"),
                            rs.getDouble("total"),
                            rs.getDouble("bayar"),
                            rs.getDouble("kembalian"),
                            rs.getString("pelanggan"),
                            rs.getString("agen"),
                            rs.getString("pelayan")
                    });
                    totalPendapatan += rs.getDouble("total");
                }
                lblTotal.setText("Total Pendapatan: Rp " + String.format("%,.0f", totalPendapatan));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal load laporan penjualan: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    // ================= PANEL LAPORAN STOK =================
    class LaporanStokPanel extends JPanel {
        private JTable tabelStok;
        private DefaultTableModel model;

        public LaporanStokPanel() {
            setLayout(new BorderLayout());

            model = new DefaultTableModel(
                    new Object[]{"Kode Menu", "Nama Menu", "Jenis Kopi", "Biji Kopi (gram)", "Stok (cangkir)"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tabelStok = new JTable(model);
            add(new JScrollPane(tabelStok), BorderLayout.CENTER);

            JPanel panelBtn = new JPanel();
            JButton btnTambahStok = new JButton("Tambah Stok");
            panelBtn.add(btnTambahStok);
            add(panelBtn, BorderLayout.SOUTH);

            btnTambahStok.addActionListener(e -> tambahStok());

            loadData();
        }

        public void loadData() {
            model.setRowCount(0);
            String sql = "SELECT kode_menu, nama_menu, jenis_kopi, biji_kopi_gram, FLOOR(biji_kopi_gram/10) AS stok FROM menu ORDER BY kode_menu ASC";
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("kode_menu"),
                            rs.getString("nama_menu"),
                            rs.getString("jenis_kopi"),
                            rs.getInt("biji_kopi_gram"),
                            rs.getInt("stok")
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal load data stok: " + ex.getMessage());
                ex.printStackTrace();
            }
        }

        private void tambahStok() {
            int row = tabelStok.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu dulu!");
                return;
            }

            String kodeMenu = model.getValueAt(row, 0).toString();
            String jenisKopi = model.getValueAt(row, 2).toString();

            int tambahanGram = 1000; // beli 1kg
            double hargaBeli;

            switch (jenisKopi.toLowerCase()) {
                case "robusta":
                    hargaBeli = 120_000;
                    break;
                case "arabika":
                    hargaBeli = 160_000;
                    break;
                case "liberika":
                    hargaBeli = 190_000;
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Jenis kopi tidak dikenali!");
                    return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);

                // 1. Ambil total pendapatan
                double totalPendapatan = 0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COALESCE(SUM(total),0) FROM transactions")) {
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) totalPendapatan = rs.getDouble(1);
                }

                if (totalPendapatan < hargaBeli) {
                    JOptionPane.showMessageDialog(this,
                            "Saldo tidak cukup! Saldo saat ini: Rp " + String.format("%,.0f", totalPendapatan) + 
                            "\nDibutuhkan: Rp " + String.format("%,.0f", hargaBeli));
                    conn.rollback();
                    return;
                }

                // 2. Tambahkan stok (biji kopi gram)
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE menu SET biji_kopi_gram = biji_kopi_gram + ? WHERE kode_menu=?")) {
                    ps.setInt(1, tambahanGram);
                    ps.setString(2, kodeMenu);
                    ps.executeUpdate();
                }

                // 3. Catat ke tabel pengeluaran
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pengeluaran (jenis_kopi, jumlah_gram, biaya) VALUES (?,?,?)")) {
                    ps.setString(1, jenisKopi);
                    ps.setInt(2, tambahanGram);
                    ps.setDouble(3, hargaBeli);
                    ps.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Stok berhasil ditambahkan 1kg!");
                loadData();

            } catch (SQLException ex) {
                try {
                    DatabaseConnection.getConnection().rollback();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    // ================= PANEL LAPORAN KEUANGAN =================
    class LaporanKeuanganPanel extends JPanel {
        private JLabel lblPenjualan;
        private JLabel lblPengeluaran;
        private JLabel lblSaldo;

        public LaporanKeuanganPanel() {
            setLayout(new GridLayout(3, 1, 10, 10));
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            lblPenjualan = new JLabel("Total Penjualan: Rp 0", SwingConstants.CENTER);
            lblPengeluaran = new JLabel("Total Pengeluaran: Rp 0", SwingConstants.CENTER);
            lblSaldo = new JLabel("Saldo Akhir: Rp 0", SwingConstants.CENTER);

            lblPenjualan.setFont(new Font("Arial", Font.BOLD, 16));
            lblPengeluaran.setFont(new Font("Arial", Font.BOLD, 16));
            lblSaldo.setFont(new Font("Arial", Font.BOLD, 18));
            lblSaldo.setForeground(Color.BLUE);

            add(lblPenjualan);
            add(lblPengeluaran);
            add(lblSaldo);

            loadData();
        }

        public void loadData() {
            try {
                // Hitung total penjualan
                double totalPenjualan = 0;
                String sqlPenjualan = "SELECT COALESCE(SUM(total), 0) as total_penjualan FROM transactions";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(sqlPenjualan)) {
                    if (rs.next()) {
                        totalPenjualan = rs.getDouble("total_penjualan");
                    }
                }

                // Hitung total pengeluaran
                double totalPengeluaran = 0;
                String sqlPengeluaran = "SELECT COALESCE(SUM(biaya), 0) as total_pengeluaran FROM pengeluaran";
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(sqlPengeluaran)) {
                    if (rs.next()) {
                        totalPengeluaran = rs.getDouble("total_pengeluaran");
                    }
                }

                double saldoAkhir = totalPenjualan - totalPengeluaran;

                lblPenjualan.setText("Total Penjualan: Rp " + String.format("%,.0f", totalPenjualan));
                lblPengeluaran.setText("Total Pengeluaran: Rp " + String.format("%,.0f", totalPengeluaran));
                lblSaldo.setText("Saldo Akhir: Rp " + String.format("%,.0f", saldoAkhir));

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal load laporan keuangan: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    // ================= PANEL SETTING =================
class SettingPanel extends JPanel {
    private JTextField txtDiskonUmum, txtDiskonMember, txtPajak, txtService;
    private JButton btnSimpan;

    public SettingPanel() {
        setLayout(new GridLayout(6, 2, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        add(new JLabel("Diskon Umum (%):"));
        txtDiskonUmum = new JTextField();
        add(txtDiskonUmum);

        add(new JLabel("Diskon Member (%):"));
        txtDiskonMember = new JTextField();
        add(txtDiskonMember);

        

        add(new JLabel("Pajak (%):"));
        txtPajak = new JTextField();
        add(txtPajak);

        add(new JLabel("Service (%):"));
        txtService = new JTextField();
        add(txtService);

        btnSimpan = new JButton("Simpan");
        add(btnSimpan);

        // kosongkan grid cell terakhir
        add(new JLabel());

        loadData();

        btnSimpan.addActionListener(e -> simpanData());
    }

    private void loadData() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT nama_setting, nilai FROM settings")) {
            while (rs.next()) {
                String nama = rs.getString("nama_setting");
                double nilai = rs.getDouble("nilai");
                switch (nama) {
                    case "diskon_umum": txtDiskonUmum.setText(String.valueOf(nilai)); break;
                    case "diskon_member": txtDiskonMember.setText(String.valueOf(nilai)); break;
                   
                    case "pajak": txtPajak.setText(String.valueOf(nilai)); break;
                    case "service": txtService.setText(String.valueOf(nilai)); break;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load pengaturan: " + ex.getMessage());
        }
    }

    private void simpanData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            updateSetting(conn, "diskon_umum", Double.parseDouble(txtDiskonUmum.getText()));
            updateSetting(conn, "diskon_member", Double.parseDouble(txtDiskonMember.getText()));
            
            updateSetting(conn, "pajak", Double.parseDouble(txtPajak.getText()));
            updateSetting(conn, "service", Double.parseDouble(txtService.getText()));

            conn.commit();
            JOptionPane.showMessageDialog(this, "Pengaturan berhasil disimpan!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan pengaturan: " + ex.getMessage());
        }
    }

   private void updateSetting(Connection conn, String nama, double nilai) throws SQLException {
    try (PreparedStatement ps = conn.prepareStatement(
            "UPDATE settings SET nilai=? WHERE nama_setting=?")) {
        ps.setDouble(1, nilai);
        ps.setString(2, nama);
        ps.executeUpdate();
    }
}
   


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new admin().setVisible(true);
        });
    }
}
}