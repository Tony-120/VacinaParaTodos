# VacinaParaTodos – laboratório de desenvolvimento (DEV)

**Apenas dados sintéticos.** O esquema foi reconstruído a partir dos DAOs existentes. Ele suporta o legado de datas textuais, não é um dump do banco original nem uma migração de produção.

O Terraform cria uma rede Docker dedicada e um container MySQL 8.4.13.1. A porta é publicada apenas em 127.0.0.1 (13306 por padrão). O usuário de aplicação dispõe somente de SELECT, INSERT, UPDATE e DELETE no banco vacina_dev; root não aceita conexões remotas. Os segredos são arquivos locais gerados aleatoriamente com permissão 600, montados somente para leitura; nenhum valor de senha é registrado nas variáveis Terraform, no plano ou no código. O estado local e os arquivos de senha são ignorados pelo Git.

## 1. Requisitos

- Docker Engine / Docker Desktop com daemon local. Em Windows, use WSL 2 com integração Docker para os comandos Terraform/Bash.
- Terraform 1.17.3, Maven 3.9+, JDK 17 ou 21, Bash, OpenSSL.
- Porta 13306 disponível. Nunca reutilize um Docker host de produção ou remoto.
- Execute na raiz do repositório, na branch de desenvolvimento.

## 2. Provisionar localmente

```bash
bash infra/dev/init-secrets.sh
terraform -chdir=infra/dev init
terraform -chdir=infra/dev fmt -check
terraform -chdir=infra/dev validate
terraform -chdir=infra/dev plan -out=dev.tfplan
terraform -chdir=infra/dev apply dev.tfplan
source infra/dev/env.sh
```

Revise o plano antes de aplicá-lo. O diretório local .secrets não deve ser compartilhado. Não regenere senhas enquanto estiver usando o banco existente; para recriar o laboratório, destrua o ambiente primeiro. A comunicação JDBC usa TLS com sslMode=REQUIRED, suficiente para uma conexão local de laboratório; produção requer verificação da identidade (VERIFY_IDENTITY) e certificados confiáveis.

## 3. Testes e uso

```bash
mvn -B -ntp clean verify
mvn -B -ntp -Dvacina.integration=true -Dtest=DevDatabaseTest test
java -Djava.awt.headless=true -jar target/VaccineForAll-1.0-SNAPSHOT-desktop.jar --self-test
```

Os cinco testes de integração exigem explicitamente o banco local vacina_dev; recusam URLs externas e usam somente registros sintéticos. O workflow correspondente executa em GitHub Actions em um runner descartável e publica somente os relatórios de teste.

Para abrir o aplicativo Swing em um ambiente gráfico local, crie a conta de teste inicial pelo terminal (a senha é solicitada sem eco):

```bash
java --class-path target/VaccineForAll-1.0-SNAPSHOT-desktop.jar infra/dev/DevBootstrap.java
java -jar target/VaccineForAll-1.0-SNAPSHOT-desktop.jar
```

Login: admin-dev. Use a senha escolhida durante a criação. O bootstrap só aceita o banco local de desenvolvimento; não use essa ferramenta contra bases de produção.

## 4. Limpar

```bash
terraform -chdir=infra/dev destroy
unset VACINA_DB_URL VACINA_DB_USER VACINA_DB_PASSWORD
rm -rf infra/dev/.secrets infra/dev/dev.tfplan
```

**A destruição remove o container e seu volume anônimo de dados de teste.** Faça isso somente para este ambiente descartável. No GitHub Actions, o cleanup ocorre mesmo se os testes falharem. Nenhuma VM, serviço Azure ou infraestrutura paga é criada. O status de deployment em dev representa este laboratório temporário, não um serviço continuamente hospedado.

## Limites

- O arquivo de lock de provedores é gerado por terraform init na primeira execução; as versões de Terraform, provider e imagem estão fixadas na configuração. Revise e versione os checksums de lock quando for promover o laboratório a uso compartilhado.
- O runner valida provisionamento e acesso JDBC, não a interface gráfica.
- A migração de informações reais e de senhas legadas exige revisão, backup, plano de rotação e teste separado. A aplicação desktop ainda utiliza acesso direto ao banco; um desenho de produção deve usar API e controles de autorização no servidor.
