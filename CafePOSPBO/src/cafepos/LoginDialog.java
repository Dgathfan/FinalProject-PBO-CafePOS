package cafepos;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Dialog login menentukan instance User (Kasir atau Manager) yang aktif. */
@SuppressWarnings({"serial", "this-escape"})
public class LoginDialog extends DialogDasar {
    private static final long serialVersionUID = 1L;

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private transient User hasil;

    /** Membuat dialog login modal. */
    public LoginDialog(Frame owner) {
        super(owner, "Masuk — COFFEECHOP POS", "Silakan login untuk memulai shift");

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 0, 6, 12);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.gridy = 0;
        form.add(Tema.label("Username", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridx = 1;
        g.insets = new Insets(6, 0, 6, 0);
        form.add(txtUsername, g);

        g.gridx = 0;
        g.gridy = 1;
        g.insets = new Insets(6, 0, 6, 12);
        form.add(Tema.label("Password", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridx = 1;
        g.insets = new Insets(6, 0, 6, 0);
        form.add(txtPassword, g);

        JLabel petunjuk = Tema.label("<html>Akun demo: <b>kasir / kasir123</b> atau <b>manager / manager123</b></html>",
                Tema.FONT_KECIL, Tema.TEKS_REDUP);
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 2;
        g.insets = new Insets(10, 0, 0, 0);
        form.add(petunjuk, g);

        TombolTema btnLogin = new TombolTema("Masuk", TombolTema.Gaya.UTAMA);
        TombolTema btnBatal = new TombolTema("Batal", TombolTema.Gaya.SEKUNDER);
        btnLogin.addActionListener(e -> login());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnLogin);

        susun(form, btnBatal, btnLogin);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtUsername.requestFocusInWindow();
            }
        });
    }

    private void login() {
        String password = new String(txtPassword.getPassword());
        hasil = AuthService.login(txtUsername.getText(), password);
        if (hasil == null) {
            tampilkanGalat("Username atau password salah.");
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }
        dispose();
    }

    /** @return User yang berhasil login, atau null jika dibatalkan/gagal */
    public User getHasil() {
        return hasil;
    }
}
