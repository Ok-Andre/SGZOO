-- =====================================================================
-- 1. ESTRUCTURA DE LA BASE DE DATOS (DDL)
-- =====================================================================
CREATE DATABASE zoo;
USE zoo;

CREATE TABLE CLASE_TAXONOMICA (
    id_clase_taxonomica INT NOT NULL AUTO_INCREMENT,
    nombre_clase VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_clase_taxonomica)
);

CREATE TABLE FAMILIA_TAXONOMICA (
    id_familia_taxonomica INT NOT NULL AUTO_INCREMENT,
    id_clase_taxonomica INT NOT NULL,
    nombre_familia VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_familia_taxonomica),
    FOREIGN KEY (id_clase_taxonomica) REFERENCES CLASE_TAXONOMICA(id_clase_taxonomica)
);

CREATE TABLE HABITAT (
    id_habitat INT NOT NULL AUTO_INCREMENT,
    nombre_habitat VARCHAR(50) NOT NULL,
    tipo_ecosistema VARCHAR(50) NOT NULL, 
    pais_origen VARCHAR(60) NOT NULL,     
    clima VARCHAR(40) NOT NULL,
    capacidad_maxima INT NOT NULL,
    PRIMARY KEY (id_habitat)
);

CREATE TABLE DIETA (
    id_dieta INT NOT NULL AUTO_INCREMENT,
    nombre_dieta VARCHAR(50) NOT NULL, 
    alimento_tipo VARCHAR(100) NOT NULL,    
    alimento_volumen VARCHAR(50) NOT NULL,  
    frecuencia VARCHAR(30) NOT NULL,   
    requerimientos_especiales TEXT,
    PRIMARY KEY (id_dieta)
);

CREATE TABLE ESPECIE (
    id_especie INT NOT NULL AUTO_INCREMENT,
    id_familia_taxonomica INT NOT NULL,
    id_habitat_principal INT NOT NULL,
    id_dieta_principal INT NOT NULL,
    nombre_cientifico VARCHAR(100) NOT NULL UNIQUE,
    nombre_comun VARCHAR(100) NOT NULL,
    procedencia VARCHAR(100) NOT NULL, 
    PRIMARY KEY (id_especie),
    FOREIGN KEY (id_familia_taxonomica) REFERENCES FAMILIA_TAXONOMICA(id_familia_taxonomica),
    FOREIGN KEY (id_habitat_principal) REFERENCES HABITAT(id_habitat),
    FOREIGN KEY (id_dieta_principal) REFERENCES DIETA(id_dieta)
);

CREATE TABLE ANIMAL (
    id_animal INT NOT NULL AUTO_INCREMENT,
    id_especie INT NOT NULL,
    nombre VARCHAR(50) DEFAULT 'Sin nombre', 
    fecha_nacimiento DATE NOT NULL,          
    sexo CHAR(1) NOT NULL,                  
    estado_salud VARCHAR(50) NOT NULL,      
    url_imagen VARCHAR(2083) NOT NULL,      
    notes TEXT,
    PRIMARY KEY (id_animal),
    FOREIGN KEY (id_especie) REFERENCES ESPECIE(id_especie),
    CONSTRAINT chk_sexo CHECK (sexo IN ('M', 'F'))
);

CREATE TABLE LOG_ALERTAS_MEDICAS (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    id_animal INT,
    fecha_alerta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    detalle VARCHAR(255)
);


-- =====================================================================
-- COMPONENTES DE LÓGICA INTERNA (VIEWS, STORED PROCEDURES, TRIGGERS)
-- =====================================================================

-- ---------------------------------------------------------------------
-- VISTAS (VIEWS)
-- ---------------------------------------------------------------------

-- Vista 1: Ficha Técnica Completa para consumo del Frontend
CREATE VIEW vista_fichas_tecnicas AS
SELECT 
    A.id_animal,
    A.nombre AS nombre_animal,
    A.fecha_nacimiento,
    A.sexo,
    A.estado_salud,
    A.url_imagen,
    E.nombre_comun,
    E.nombre_cientifico,
    E.procedencia,
    H.nombre_habitat,
    H.tipo_ecosistema,
    D.nombre_dieta,
    D.alimento_tipo,      
    D.alimento_volumen    
FROM ANIMAL A
JOIN ESPECIE E ON A.id_especie = E.id_especie
JOIN HABITAT H ON E.id_habitat_principal = H.id_habitat
JOIN DIETA D ON E.id_dieta_principal = D.id_dieta;

-- Vista 2: Control de Capacidad Máxima de Ecosistemas
CREATE VIEW vista_ocupacion_ecosistemas AS
SELECT 
    H.tipo_ecosistema,
    COUNT(A.id_animal) AS total_animales,
    H.capacidad_maxima
FROM HABITAT H
LEFT JOIN ESPECIE E ON H.id_habitat = E.id_habitat_principal
LEFT JOIN ANIMAL A ON E.id_especie = A.id_especie
GROUP BY H.id_habitat, H.tipo_ecosistema, H.capacidad_maxima;

-- Vista 3: Mapeo Taxonómico Completo
CREATE VIEW vista_arbol_taxonomico AS
SELECT 
    C.nombre_clase AS Clase,
    F.nombre_familia AS Familia,
    E.nombre_comun AS Especie
FROM ESPECIE E
JOIN FAMILIA_TAXONOMICA F ON E.id_familia_taxonomica = F.id_familia_taxonomica
JOIN CLASE_TAXONOMICA C ON F.id_clase_taxonomica = C.id_clase_taxonomica;


-- ---------------------------------------------------------------------
-- PROCEDIMIENTOS ALMACENADOS (STORED PROCEDURES)
-- ---------------------------------------------------------------------
DELIMITER //

-- SP 1: Registro Seguro verificando la capacidad máxima del hábitat de la especie
CREATE PROCEDURE sp_RegistrarAnimal(
    IN p_id_especie INT,
    IN p_nombre VARCHAR(50),
    IN p_fecha_nacimiento DATE,
    IN p_sexo CHAR(1),
    IN p_estado_salud VARCHAR(50),
    IN p_url_imagen VARCHAR(2083)
)
BEGIN
    DECLARE v_capacidad_max INT;
    DECLARE v_actuales INT;
    DECLARE v_habitat INT;
    
    SELECT id_habitat_principal INTO v_habitat FROM ESPECIE WHERE id_especie = p_id_especie;
    SELECT capacidad_maxima INTO v_capacidad_max FROM HABITAT WHERE id_habitat = v_habitat;
    
    SELECT COUNT(*) INTO v_actuales FROM ANIMAL A 
    JOIN ESPECIE E ON A.id_especie = E.id_especie 
    WHERE E.id_habitat_principal = v_habitat;
    
    IF v_actuales < v_capacidad_max THEN
        INSERT INTO ANIMAL (id_especie, nombre, fecha_nacimiento, sexo, estado_salud, url_imagen)
        VALUES (p_id_especie, p_nombre, p_fecha_nacimiento, p_sexo, p_estado_salud, p_url_imagen);
        SELECT 'Registro exitoso. El hábitat cuenta con espacio.' AS Mensaje;
    ELSE
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Operación cancelada: Límite de capacidad en el hábitat.';
    END IF;
END //

-- SP 2: Actualización Global de Dieta para una especie específica
CREATE PROCEDURE sp_ActualizarDietaEspecie(
    IN p_id_especie INT,
    IN p_id_nueva_dieta INT
)
BEGIN
    UPDATE ESPECIE 
    SET id_dieta_principal = p_id_nueva_dieta 
    WHERE id_especie = p_id_especie;
    SELECT 'Régimen alimenticio modificado para toda la especie.' AS Mensaje;
END //

-- SP 3: Consulta Rápida de Contingencias Médicas para el Tablero Frontend
CREATE PROCEDURE sp_AnimalesEnObservacion()
BEGIN
    SELECT id_animal, nombre, estado_salud, url_imagen 
    FROM ANIMAL 
    WHERE estado_salud NOT IN ('Excelente', 'Sano');
END //

DELIMITER ;


-- ---------------------------------------------------------------------
-- DISPARADORES (TRIGGERS)
-- ---------------------------------------------------------------------
DELIMITER //

-- TRIGGER 1 (BEFORE): Validador estricto del protocolo de imagen web
CREATE TRIGGER tg_ValidarUrlImagen_BEFORE
BEFORE INSERT ON ANIMAL
FOR EACH ROW
BEGIN
    IF NEW.url_imagen NOT LIKE 'http://%' AND NEW.url_imagen NOT LIKE 'https://%' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Error DDL: La URL de la imagen del frontend debe iniciar con http o https.';
    END IF;
END //

-- TRIGGER 2 (AFTER): Automatización de alertas médicas críticas en bitácora
CREATE TRIGGER tg_AuditoriaSalud_AFTER
AFTER UPDATE ON ANIMAL
FOR EACH ROW
BEGIN
    IF OLD.estado_salud <> NEW.estado_salud AND NEW.estado_salud IN ('Tratamiento', 'Crítico', 'En observación') THEN
        INSERT INTO LOG_ALERTAS_MEDICAS (id_animal, detalle)
        VALUES (NEW.id_animal, CONCAT('Alerta Veterinaria: ', NEW.nombre, ' migró a estado ', NEW.estado_salud));
    END IF;
END //

DELIMITER ;


select* from animal;