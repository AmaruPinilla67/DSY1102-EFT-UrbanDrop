DROP DATABASE IF EXISTS urbandrop_db;
CREATE DATABASE urbandrop_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE urbandrop_db;

CREATE TABLE proveedor (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    id_fiscal VARCHAR(15) NOT NULL UNIQUE,
    nombre_marca VARCHAR(60) NOT NULL,
    pais_origen VARCHAR(30) NOT NULL
);

CREATE TABLE tipo_prenda (
    id_tipo INT PRIMARY KEY,
    nombre_tipo VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE estado_prenda (
    id_estado INT PRIMARY KEY,
    nombre_estado VARCHAR(35) NOT NULL UNIQUE
);

CREATE TABLE prenda_importada (
    codigo VARCHAR(10) PRIMARY KEY,
    nombre_modelo VARCHAR(80) NOT NULL,
    talla_origen VARCHAR(5) NOT NULL,
    precio_base INT NOT NULL,
    id_tipo INT NOT NULL,
    id_estado INT NOT NULL,
    id_proveedor INT NOT NULL,
    ancho_pecho_cm DECIMAL(5,2) NULL,
    tipo_corte VARCHAR(25) NULL,
    cintura_cm DECIMAL(5,2) NULL,
    largo_pierna_cm DECIMAL(5,2) NULL,
    CONSTRAINT fk_prenda_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_prenda(id_tipo),
    CONSTRAINT fk_prenda_estado FOREIGN KEY (id_estado) REFERENCES estado_prenda(id_estado),
    CONSTRAINT fk_prenda_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor)
);

INSERT INTO tipo_prenda VALUES (1, 'PrendaSuperior'), (2, 'PrendaInferior');

INSERT INTO estado_prenda VALUES
(1, 'En tránsito'),
(2, 'En revisión de tallaje'),
(3, 'Disponible en tienda'),
(4, 'Vendida');

INSERT INTO proveedor (id_fiscal, nombre_marca, pais_origen) VALUES
('CN-882190', 'Shenzhen Street Lab', 'China'),
('KR-441092', 'Seoul Archive Studio', 'Corea del Sur'),
('US-990312', 'LA Heavyweight Supply', 'EE.UU.');

INSERT INTO prenda_importada VALUES
('STR-0001', 'Hoodie Heavy Boxy 500gsm', 'XL', 35000, 1, 3, 1, 62.5, 'Boxy Fit', NULL, NULL),
('STR-0002', 'Chaqueta Varsity Tokyo', 'L', 58000, 1, 2, 2, 59.0, 'Oversize', NULL, NULL),
('STR-0003', 'Polera Vintage Washed', 'M', 18000, 1, 1, 3, 52.0, 'Regular', NULL, NULL),
('STR-0004', 'Pantalón Cargo Parachute', 'XL', 42000, 2, 3, 1, NULL, NULL, 86.0, 104.0),
('STR-0005', 'Jeans Baggy Raw Denim', 'L', 46000, 2, 1, 2, NULL, NULL, 82.0, 102.0);
