CREATE DATABASE IF NOT EXISTS guarderia;
USE guarderia;

CREATE DATABASE IF NOT EXISTS guarderia
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE guarderia;

-- =========================================
-- 1. GUARDERIA
-- =========================================
CREATE TABLE IF NOT EXISTS guarderia (
    id_guarderia INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(150)
) ENGINE=InnoDB;

-- =========================================
-- 2. NINO
-- =========================================
CREATE TABLE IF NOT EXISTS nino (
    id_nino INT AUTO_INCREMENT PRIMARY KEY,
    numero_matricula INT NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE,
    fecha_ingreso DATE,
    fecha_baja DATE,
    direccion VARCHAR(150)
) ENGINE=InnoDB;

-- =========================================
-- 3. RESPONSABLE_PAGO
-- =========================================
CREATE TABLE IF NOT EXISTS responsable_pago (
    id_responsable INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    direccion VARCHAR(150),
    telefono VARCHAR(20),
    numero_cuenta_bancaria VARCHAR(40)
) ENGINE=InnoDB;

-- =========================================
-- 4. ACUDIENTE
-- =========================================
CREATE TABLE IF NOT EXISTS acudiente (
    id_acudiente INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    direccion VARCHAR(150),
    telefono VARCHAR(20)
) ENGINE=InnoDB;

-- =========================================
-- 5. MENU
-- =========================================
CREATE TABLE IF NOT EXISTS menu (
    id_menu INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    descripcion VARCHAR(200)
) ENGINE=InnoDB;

-- =========================================
-- 6. PLATO
-- =========================================
CREATE TABLE IF NOT EXISTS plato (
    id_plato INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(200),
    precio DECIMAL(10,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB;

-- =========================================
-- 7. INGREDIENTE
-- =========================================
CREATE TABLE IF NOT EXISTS ingrediente (
    id_ingrediente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- =========================================
-- 8. ALERGIA
-- =========================================
CREATE TABLE IF NOT EXISTS alergia (
    id_alergia INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(200)
) ENGINE=InnoDB;

-- =========================================
-- 9. COSTO_GUARDERIA
-- =========================================
CREATE TABLE IF NOT EXISTS costo_guarderia (
    id_costo INT AUTO_INCREMENT PRIMARY KEY,
    costo_fijo_mensual DECIMAL(10,2) NOT NULL,
    fecha_inicio_vigencia DATE NOT NULL,
    fecha_fin_vigencia DATE,
    id_guarderia INT NOT NULL,
    CONSTRAINT fk_costo_guarderia
        FOREIGN KEY (id_guarderia)
        REFERENCES guarderia(id_guarderia)
) ENGINE=InnoDB;

-- =========================================
-- 10. NINO_RESPONSABLE
-- =========================================
CREATE TABLE IF NOT EXISTS nino_responsable (
    id_nino INT NOT NULL,
    id_responsable INT NOT NULL,
    responsable_pago BOOLEAN NOT NULL DEFAULT FALSE,
    autorizado_recoger BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id_nino, id_responsable),
    CONSTRAINT fk_nr_nino
        FOREIGN KEY (id_nino) REFERENCES nino(id_nino),
    CONSTRAINT fk_nr_responsable
        FOREIGN KEY (id_responsable)
        REFERENCES responsable_pago(id_responsable)
) ENGINE=InnoDB;

-- =========================================
-- 11. NINO_ACUDIENTE
-- =========================================
CREATE TABLE IF NOT EXISTS nino_acudiente (
    id_nino INT NOT NULL,
    id_acudiente INT NOT NULL,
    parentesco VARCHAR(50),
    PRIMARY KEY (id_nino, id_acudiente),
    CONSTRAINT fk_na_nino
        FOREIGN KEY (id_nino) REFERENCES nino(id_nino),
    CONSTRAINT fk_na_acudiente
        FOREIGN KEY (id_acudiente)
        REFERENCES acudiente(id_acudiente)
) ENGINE=InnoDB;

-- =========================================
-- 12. MENU_PLATO
-- =========================================
CREATE TABLE IF NOT EXISTS menu_plato (
    id_menu INT NOT NULL,
    id_plato INT NOT NULL,
    PRIMARY KEY (id_menu, id_plato),
    CONSTRAINT fk_mp_menu
        FOREIGN KEY (id_menu) REFERENCES menu(id_menu),
    CONSTRAINT fk_mp_plato
        FOREIGN KEY (id_plato) REFERENCES plato(id_plato)
) ENGINE=InnoDB;

-- =========================================
-- 13. PLATO_INGREDIENTE
-- =========================================
CREATE TABLE IF NOT EXISTS plato_ingrediente (
    id_plato INT NOT NULL,
    id_ingrediente INT NOT NULL,
    PRIMARY KEY (id_plato, id_ingrediente),
    CONSTRAINT fk_pi_plato
        FOREIGN KEY (id_plato) REFERENCES plato(id_plato),
    CONSTRAINT fk_pi_ingrediente
        FOREIGN KEY (id_ingrediente)
        REFERENCES ingrediente(id_ingrediente)
) ENGINE=InnoDB;

-- =========================================
-- 14. CONSUMO
-- =========================================
CREATE TABLE IF NOT EXISTS consumo (
    id_consumo INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    observacion VARCHAR(250),
    id_nino INT NOT NULL,
    id_menu INT NOT NULL,
    CONSTRAINT fk_consumo_nino
        FOREIGN KEY (id_nino) REFERENCES nino(id_nino),
    CONSTRAINT fk_consumo_menu
        FOREIGN KEY (id_menu) REFERENCES menu(id_menu)
) ENGINE=InnoDB;

-- =========================================
-- 15. CONSUMO_PLATO
-- =========================================
CREATE TABLE IF NOT EXISTS consumo_plato (
    id_consumo INT NOT NULL,
    id_plato INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_consumo, id_plato),
    CONSTRAINT fk_cp_consumo
        FOREIGN KEY (id_consumo) REFERENCES consumo(id_consumo),
    CONSTRAINT fk_cp_plato
        FOREIGN KEY (id_plato) REFERENCES plato(id_plato)
) ENGINE=InnoDB;

-- =========================================
-- 16. NINO_ALERGIA
-- =========================================
CREATE TABLE IF NOT EXISTS nino_alergia (
    id_nino INT NOT NULL,
    id_alergia INT NOT NULL,
    PRIMARY KEY (id_nino, id_alergia),
    CONSTRAINT fk_nal_nino
        FOREIGN KEY (id_nino) REFERENCES nino(id_nino),
    CONSTRAINT fk_nal_alergia
        FOREIGN KEY (id_alergia) REFERENCES alergia(id_alergia)
) ENGINE=InnoDB;

SHOW TABLES;