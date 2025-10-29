import javax.swing.*;
import java.awt.*;

public class StrukFrame extends JFrame {
    private JTextArea txtStruk;

    public StrukFrame(String isiStruk) {
        setTitle("Struk Pembayaran");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtStruk = new JTextArea();
        txtStruk.setEditable(false);
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStruk.setText(isiStruk);

        JScrollPane scrollPane = new JScrollPane(txtStruk);
        add(scrollPane);

        setVisible(true);
    }
}
