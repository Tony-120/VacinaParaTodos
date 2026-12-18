# VaccineForAll — Sistema de Gerenciamento de Vacinação

Aplicação desktop desenvolvida em Java para apoiar o cadastro de pacientes, usuários e o acompanhamento de vacinação.

## Funcionalidades

- Autenticação de usuários e controle de acesso por perfil.
- Cadastro, consulta, atualização e remoção de pacientes.
- Gerenciamento de usuários.
- Registro de datas de vacinação e relatórios por faixa etária.

## Tecnologias

- Java 8
- Swing (interface desktop)
- JDBC
- MySQL 8
- Maven
- JCalendar

## Pré-requisitos

- JDK 8 ou superior.
- Maven 3.6 ou superior.
- MySQL 8 e um banco chamado `dbprojectcovid`.
- Estrutura de tabelas compatível com as consultas da aplicação.

## Configuração do banco

As credenciais não devem ser armazenadas no código-fonte. Configure as variáveis de ambiente antes de executar:

| Variável | Obrigatória | Padrão |
|---|---:|---|
| `DB_HOST` | Não | `localhost` |
| `DB_PORT` | Não | `3306` |
| `DB_NAME` | Não | `dbprojectcovid` |
| `DB_USER` | Sim | — |
| `DB_PASSWORD` | Sim | — |

Exemplo no Linux/macOS:

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=dbprojectcovid
export DB_USER=seu_usuario
export DB_PASSWORD='sua_senha'
```

No PowerShell:

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "dbprojectcovid"
$env:DB_USER = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
```

Nunca compartilhe credenciais reais em commits, prints ou arquivos versionados. Caso uma senha já tenha sido publicada no histórico do Git, altere-a no MySQL: remover o valor do código atual não apaga versões antigas do histórico.

## Compilar e executar

Na raiz do projeto:

```bash
mvn clean package
```

Execute a classe principal `baseProject.Main` pela IDE ou configure o plugin Maven de execução no ambiente local.

## Integração contínua

O workflow em `.github/workflows/java-ci.yml` executa `mvn clean package` em pushes para a branch de modernização e em pull requests direcionadas à `master`. O resultado do primeiro pipeline ainda precisa ser acompanhado no GitHub.

## Segurança — pontos em evolução

- Credenciais JDBC carregadas por variáveis de ambiente.
- Consultas de pesquisa com parâmetros e lista permitida de colunas.
- Recursos JDBC fechados com try-with-resources nos fluxos já refatorados.
- A autenticação ainda utiliza o formato de senha legado do banco. Antes de adotar o sistema em produção, é necessário migrar para hash de senha com salt (por exemplo, BCrypt ou Argon2), revisar permissões e validar o esquema do banco.
- A aplicação é um projeto desktop/acadêmico e ainda precisa de testes automatizados e revisão completa das telas e operações de persistência.

## Próximas melhorias

1. Padronizar nomes de classes, métodos e atributos.
2. Refatorar os DAOs de consulta para retornar objetos/listas em vez de expor `ResultSet`.
3. Migrar datas para a API `java.time`.
4. Implementar hash de senhas e testes de autenticação.
5. Adicionar testes automatizados de persistência com banco isolado.
