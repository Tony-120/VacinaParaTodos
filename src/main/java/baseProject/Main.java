package baseProject;

import viewProject.TelaLogin;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--self-test".equals(args[0])) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Class.forName("com.toedter.calendar.JDateChooser");
            String[] icons = {"add-user.png", "broom.png", "captura-de-tela.png", "diskette.png", "exit.png", "logo_fundo_azul.png", "pencil.png", "remove-user.png", "search.png", "tela_login.png"};
            for (String icon : icons) {
                if (Main.class.getResource("/imagens/" + icon) == null) {
                    throw new IllegalStateException("Missing resource: " + icon);
                }
            }
            System.out.println("Desktop package smoke test passed (" + icons.length + " assets).");
            return;
        }
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
