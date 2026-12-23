package baseProject;

public class Cadastro {
    private int iduser;
    private String nome;
    private String fone;
    private String login;
    private String senha;
    private String perfil;

    public Cadastro() { }
    public Cadastro(String usuario, String fone, String login, String senha, String perfil) {
        this.nome = usuario; this.fone = fone; this.login = login; this.senha = senha; this.perfil = perfil;
    }
    public Cadastro(int iduser, String nome, String fone, String login, String senha, String perfil) {
        this.iduser = iduser; this.nome = nome; this.fone = fone; this.login = login; this.senha = senha; this.perfil = perfil;
    }
    public Cadastro(int iduser) { this.iduser = iduser; }
    public int getIduser() { return iduser; }
    public void setIduser(int iduser) { this.iduser = iduser; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getFone() { return fone; }
    public void setFone(String fone) { this.fone = fone; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    /** Retorna string vazia quando a senha não foi preenchida em uma consulta. */
    public String getSenha() { return senha == null ? "" : senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
}