/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginMember extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel;
    private Kasir10 kasirForm; // referensi ke form Kasir

    public LoginMember(Kasir10 kasirForm) {
        this.kasirForm = kasirForm;

        setTitle("Login Member");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblUser = new JLabel("Username:");
        JLabel lblPass = new JLabel("Password:");

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        btnLogin = new JButton("Login");
        btnCancel = new JButton("Cancel");

        panel.add(lblUser);
        panel.add(txtUsername);
        panel.add(lblPass);
        panel.add(txtPassword);
        panel.add(btnLogin);
        panel.add(btnCancel);

        add(panel);

        // action tombol
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginMember();
                // Jika login sebagai member
  // tanpa diskon

            }
        });

        btnCancel.addActionListener(e -> dispose());
    }

    private void loginMember() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password harus diisi!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT level FROM member WHERE username=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if(rs.next()) {
                int level = rs.getInt("level"); // level member dari DB
                double diskon = 0.0;

                if(level == 1) diskon = 0.10;
                else if(level == 2) diskon = 0.20;
                else if(level == 3) diskon = 0.30;

                kasirForm.setDiskonMember(diskon);

                JOptionPane.showMessageDialog(this, 
                        "Login sukses! Anda member level " + level + 
                        " dengan diskon " + (int)(diskon*100) + "%");

                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Login gagal, periksa username/password!");
            }

        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}

