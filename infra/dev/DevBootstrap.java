import java.io.Console;
import java.util.Arrays;
import baseProject.Cadastro;
import usuario.DAO.CadastroDAO;

/** Creates an initial synthetic administrator only in a local development database. */
class DevBootstrap {
    public static void main(String[] args) throws Exception {
        String url = System.getenv("VACINA_DB_URL");
        if (url == null || !url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/vacina_dev\\?.*")
                || !"vacina_app".equals(System.getenv("VACINA_DB_USER"))) {
            throw new IllegalStateException("Use exclusivamente o ambiente local vacina_dev.");
        }
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Execute em um terminal interativo.");
        char[] password = console.readPassword("Senha para o admin-dev (mínimo 12 caracteres): ");
        char[] confirmation = console.readPassword("Confirme a senha: ");
        try {
            if (password == null || confirmation == null || password.length < 12 || !Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException("Senha inválida ou confirmação diferente.");
            }
            Cadastro cadastro = new Cadastro("ADMINISTRADOR FICTÍCIO", "SEM TELEFONE", "admin-dev", new String(password), "Admin");
            try {
                int id = new CadastroDAO().incluirCadastro(cadastro);
                System.out.println("Conta local admin-dev criada. ID = " + id);
            } finally {
                cadastro.setSenha(null);
            }
        } finally {
            if (password != null) Arrays.fill(password, (char) 0);
            if (confirmation != null) Arrays.fill(confirmation, (char) 0);
        }
    }
}
