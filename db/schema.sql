USE mismacasa;

-- Borrado en orden inverso para poder volver a ejecutar el script
DROP TABLE IF EXISTS gasto;
DROP TABLE IF EXISTS mensaje_chat;
DROP TABLE IF EXISTS chat;
DROP TABLE IF EXISTS solicitud;
DROP TABLE IF EXISTS incluye;
DROP TABLE IF EXISTS anuncio_companero;
DROP TABLE IF EXISTS anuncio_piso;
DROP TABLE IF EXISTS vive;
DROP TABLE IF EXISTS piso;
DROP TABLE IF EXISTS casero;
DROP TABLE IF EXISTS estudiante;
DROP TABLE IF EXISTS usuario;

-- USUARIO (especialización disjunta y total: ESTUDIANTE / CASERO)
CREATE TABLE usuario (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         nombre VARCHAR(100) NOT NULL,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         contrasena_hash VARCHAR(255) NOT NULL,
                         fecha_nac DATE,
                         rol ENUM('ESTUDIANTE','CASERO') NOT NULL
);

CREATE TABLE estudiante (
                            id BIGINT PRIMARY KEY,
                            FOREIGN KEY (id) REFERENCES usuario(id)
);

CREATE TABLE casero (
                        id BIGINT PRIMARY KEY,
                        FOREIGN KEY (id) REFERENCES usuario(id)
);

-- PISO (relación CASERO_DE: cada piso tiene un único casero)
CREATE TABLE piso (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      casero_id BIGINT NOT NULL,
                      direccion VARCHAR(200) NOT NULL,
                      zona VARCHAR(100) NOT NULL,
                      precio DECIMAL(8,2) NOT NULL,
                      plazas INT NOT NULL CHECK (plazas > 0),
                      preferencias VARCHAR(255),
                      caracteristicas VARCHAR(255),
                      FOREIGN KEY (casero_id) REFERENCES casero(id),
                      INDEX idx_piso_busqueda (zona, precio)
);

-- VIVE (guarda fechas de entrada y salida para conservar el histórico)
CREATE TABLE vive (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      estudiante_id BIGINT NOT NULL,
                      piso_id BIGINT NOT NULL,
                      fecha_entrada DATE NOT NULL,
                      fecha_salida DATE NULL,
                      FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
                      FOREIGN KEY (piso_id) REFERENCES piso(id)
);

-- ANUNCIO_PISO (relación TIENE: asociado a un piso)
CREATE TABLE anuncio_piso (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              piso_id BIGINT NOT NULL,
                              plazas_buscadas INT NOT NULL,
                              requisitos TEXT,
                              activo BOOLEAN NOT NULL DEFAULT TRUE,
                              FOREIGN KEY (piso_id) REFERENCES piso(id)
);

-- ANUNCIO_COMPAÑERO (relación PUBLICA: lo publica un usuario)
CREATE TABLE anuncio_companero (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   usuario_id BIGINT NOT NULL,
                                   presupuesto DECIMAL(8,2) NOT NULL,
                                   zona VARCHAR(100) NOT NULL,
                                   preferencias TEXT,
                                   fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   activo BOOLEAN NOT NULL DEFAULT TRUE,
                                   FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- INCLUYE (varios estudiantes pueden buscar piso juntos en un anuncio)
CREATE TABLE incluye (
                         anuncio_companero_id BIGINT NOT NULL,
                         estudiante_id BIGINT NOT NULL,
                         PRIMARY KEY (anuncio_companero_id, estudiante_id),
                         FOREIGN KEY (anuncio_companero_id) REFERENCES anuncio_companero(id),
                         FOREIGN KEY (estudiante_id) REFERENCES estudiante(id)
);

-- SOLICITUD (petición de un estudiante para unirse a un piso)
CREATE TABLE solicitud (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           estudiante_id BIGINT NOT NULL,
                           piso_id BIGINT NOT NULL,
                           estado ENUM('PENDIENTE_INQUILINOS','PENDIENTE_CASERO','ACEPTADA','RECHAZADA') NOT NULL,
                           fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           FOREIGN KEY (estudiante_id) REFERENCES estudiante(id),
                           FOREIGN KEY (piso_id) REFERENCES piso(id),
                           INDEX idx_solicitud_piso_estado (piso_id, estado)
);

-- CHAT (SE_COMUNICA: de un piso, de un anuncio de compañero o de una solicitud)
CREATE TABLE chat (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      nombre VARCHAR(100),
                      piso_id BIGINT NULL,
                      anuncio_companero_id BIGINT NULL,
                      solicitud_id BIGINT NULL,
                      FOREIGN KEY (piso_id) REFERENCES piso(id),
                      FOREIGN KEY (anuncio_companero_id) REFERENCES anuncio_companero(id),
                      FOREIGN KEY (solicitud_id) REFERENCES solicitud(id)
);

-- MENSAJE_CHAT (CONTIENE y ESCRITO_POR; usuario_id vacío = mensaje del sistema)
CREATE TABLE mensaje_chat (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              chat_id BIGINT NOT NULL,
                              usuario_id BIGINT NULL,
                              tipo ENUM('USUARIO','SISTEMA') NOT NULL DEFAULT 'USUARIO',
                              mensaje TEXT NOT NULL,
                              fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (chat_id) REFERENCES chat(id),
                              FOREIGN KEY (usuario_id) REFERENCES usuario(id),
                              INDEX idx_mensaje_chat (chat_id, fecha)
);

-- GASTO (GENERA: lo genera un usuario; ASOCIADO_A: de un piso)
CREATE TABLE gasto (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       usuario_id BIGINT NOT NULL,
                       piso_id BIGINT NOT NULL,
                       concepto VARCHAR(150) NOT NULL,
                       importe DECIMAL(8,2) NOT NULL,
                       fecha DATE NOT NULL,
                       FOREIGN KEY (usuario_id) REFERENCES usuario(id),
                       FOREIGN KEY (piso_id) REFERENCES piso(id)
);