# Sistema de Vacinação COVID-19

Projeto acadêmico desenvolvido na Universidade São Judas Tadeu: aplicação desktop Java Swing para cadastro de usuários, prioridade por idade e acompanhamento de vacinação, com armazenamento MySQL.

## Executar localmente

Pré-requisitos: JDK 17 ou superior (CI usa Temurin 21), Maven 3.9+ e banco MySQL 8+ com as tabelas existentes `tb_usuario` e `tb_pacientes`. O esquema de desenvolvimento em `infra/dev/schema.sql` foi inferido do código legado e não é uma migração certificada de produção: não execute sobre uma base real antes de revisar schema, permissões e realizar backup.

Configure estas variáveis de ambiente fora do Git:

| Variável | Exemplo / finalidade |
| --- | --- |
| VACINA_DB_URL | `jdbc:mysql://localhost:3306/dbprojectcovid` (somente desenvolvimento local) |
| VACINA_DB_USER | usuário de aplicação com privilégios mínimos |
| VACINA_DB_PASSWORD | senha definida no ambiente, nunca no código |

Para uma conexão remota use TLS com `sslMode=VERIFY_IDENTITY` e certificados confiáveis. Não use uma conta administrativa do MySQL.

```sh
mvn -B -ntp clean verify
java -Djava.awt.headless=true -jar target/VaccineForAll-1.0-SNAPSHOT-desktop.jar --self-test
java -jar target/VaccineForAll-1.0-SNAPSHOT-desktop.jar
```

## Migração de senhas (obrigatória antes de uso)

Antes de testar com a base original:

1. Pare a aplicação antiga e faça backup seguro. Revogue e substitua as credenciais do banco que foram anteriormente versionadas.
2. Em uma cópia de teste, verifique os logins duplicados e amplie a coluna `tb_usuario.senha` para comportar pelo menos 255 caracteres (preserve os demais atributos da coluna e revise o DDL com o DBA). Garanta logins únicos.
3. Redefina a senha de uma conta administrativa EXISTENTE pelo terminal, com as variáveis de ambiente configuradas. A ferramenta solicita a senha sem eco, não a recebe por argumento e não imprime o hash:

```sh
java -cp target/VaccineForAll-1.0-SNAPSHOT-desktop.jar security.PasswordReset LOGIN_EXISTENTE
```

4. Redefina as demais contas pelo procedimento autorizado. Senhas antigas em texto puro não são aceitas pelo novo login. Em edição de conta, senha vazia mantém a senha atual.
5. Teste login, perfis Admin/Atendente, buscas e os fluxos CRUD com dados fictícios. Não foi validado contra uma instância MySQL real. Não importe dados reais de saúde para CI.

## Ambiente de desenvolvimento com Terraform

O laboratório em [infra/dev](infra/dev/README.md) provisiona MySQL 8.4 LTS com Docker local, rede dedicada, porta de loopback 13306, segredos locais gerados aleatoriamente e usuário de aplicação sem privilégios de DDL. Não existem recursos de nuvem nem dados de pacientes reais. O workflow `Dev environment | Terraform` executa init, fmt, validate, plan, apply, cinco testes JDBC de integração (autenticação, dados sintéticos e privilégio mínimo) e destroy no runner.

## CI/CD e DevSecOps

- Em pull requests para `master`, pushes em `master` e execução manual, GitHub Actions compila e testa com Maven em Linux e Windows, empacota um JAR executável, verifica o pacote sem GUI/banco e disponibiliza JAR e SHA-256 como artefatos do run.
- CodeQL analisa Java (SAST), Dependency Review avalia novas dependências de PRs e falha para severidade alta/crítica, Dependabot propõe atualizações semanais de Maven e Actions.
- Habilite o dependency graph, code scanning, secret scanning e push protection conforme disponibilidade da conta. Configure os checks como obrigatórios antes de exigir aprovação de PRs. Esta atualização não muda configurações administrativas.
- A entrega é um artefato para instalação desktop; não é um deploy para Azure Functions. Não há publicação automática em produção nem criação de releases.
- O histórico Git antigo ainda pode conter segredos: rotação é obrigatória; avalie remoção de histórico com os mantenedores em procedimento separado.
- JCalendar 1.4 é uma dependência legada preservada para manter a interface; avalie substituição e alertas de vulnerabilidades. Não se presume conformidade LGPD nem prontidão para produção.

## Contribuição

Use branches e pull requests revisados; não envie credenciais, dados reais de pacientes ou arquivos de configuração pessoal.
