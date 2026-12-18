package baseProject;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import viewProject.TelaLogin;

/**
 * Ponto de entrada da aplicação VaccineForAll.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarAparencia();
            new TelaLogin().setVisible(true);
        });
    }

    private static void configurarAparencia() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception exception) {
            // A aplicação continua com a aparência padrão caso Nimbus não esteja disponível.
            System.err.println("Não foi possível carregar o tema Nimbus: "
                    + exception.getMessage());
        }
    }
}
