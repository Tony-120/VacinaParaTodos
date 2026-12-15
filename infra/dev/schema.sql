-- Synthetic development schema inferred from the existing Java DAOs.
-- Never run this on production or a real patient database.
USE vacina_dev;

CREATE TABLE tb_usuario (
    iduser INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    fone VARCHAR(30) NOT NULL,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    CONSTRAINT ck_perfil CHECK (perfil IN ('Admin', 'Atendente'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_pacientes (
    pac_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    pac_nome VARCHAR(150) NOT NULL,
    pac_idade INT NOT NULL,
    pac_ende VARCHAR(255) NOT NULL,
    pac_tel VARCHAR(30) NOT NULL,
    pac_rg VARCHAR(30) NOT NULL,
    -- Preserve the legacy format used by the Swing application.
    pac_dtcadastro VARCHAR(19) NOT NULL,
    pac_area_saude INT NOT NULL,
    pac_dtvacinacao VARCHAR(19) NULL,
    CONSTRAINT ck_idade CHECK (pac_idade >= 0 AND pac_idade <= 130),
    CONSTRAINT ck_area CHECK (pac_area_saude IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- The image creates vacina_app before loading initialization scripts.
-- Remove DDL / admin rights, keep only the application's necessary CRUD.
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'vacina_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON `vacina\_dev`.* TO 'vacina_app'@'%';
