DROP DATABASE IF EXISTS kahoot_db;

CREATE DATABASE kahoot_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE kahoot_db;

-- 1. Categorías del Banco de Preguntas

CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

-- Preguntas (Opciones A, B, C, D)
CREATE TABLE preguntas (
    id_pregunta INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    enunciado TEXT NOT NULL,
    opcion_a VARCHAR(255) NOT NULL,
    opcion_b VARCHAR(255) NOT NULL,
    opcion_c VARCHAR(255) NOT NULL,
    opcion_d VARCHAR(255) NOT NULL,
    respuesta_correcta ENUM('A', 'B', 'C', 'D') NOT NULL,
    CONSTRAINT fk_pregunta_categoria 
        FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
        ON DELETE CASCADE
);

-- 3. Salas de juego un maximo 8 jugadores 
CREATE TABLE salas (
    id_sala INT AUTO_INCREMENT PRIMARY KEY,
    nombre_sala VARCHAR(100) NOT NULL,
    pin VARCHAR(6) NOT NULL UNIQUE,
    id_categoria INT NOT NULL,
    max_jugadores INT NOT NULL DEFAULT 8,
    cantidad_preguntas INT NOT NULL DEFAULT 10,
    tiempo_por_pregunta INT NOT NULL DEFAULT 20,
    ronda_actual INT NOT NULL DEFAULT 0,
    estado ENUM('ESPERANDO', 'EN_CURSO', 'FINALIZADA') NOT NULL DEFAULT 'ESPERANDO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_max_jugadores CHECK (max_jugadores BETWEEN 2 AND 8),
    CONSTRAINT fk_sala_categoria 
        FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria)
);

--  Jugadores en la sala
CREATE TABLE jugadores_sala (
    id_jugador_sala INT AUTO_INCREMENT PRIMARY KEY,
    id_sala INT NOT NULL,
    nombre_jugador VARCHAR(50) NOT NULL,
    es_anfitrion BOOLEAN NOT NULL DEFAULT FALSE,
    esta_listo BOOLEAN NOT NULL DEFAULT FALSE,
    puntaje INT NOT NULL DEFAULT 0,
    fecha_union TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_jugador_por_sala UNIQUE (id_sala, nombre_jugador),
    CONSTRAINT fk_jugador_sala 
        FOREIGN KEY (id_sala) REFERENCES salas(id_sala)
        ON DELETE CASCADE
);

--  Respuestas por ronda
CREATE TABLE respuestas_jugadores (
    id_respuesta INT AUTO_INCREMENT PRIMARY KEY,
    id_sala INT NOT NULL,
    id_jugador_sala INT NOT NULL,
    id_pregunta INT NOT NULL,
    numero_ronda INT NOT NULL,
    opcion_elegida ENUM('A', 'B', 'C', 'D') NOT NULL,
    es_correcta BOOLEAN NOT NULL,
    puntos_obtenidos INT NOT NULL DEFAULT 0,
    CONSTRAINT uq_respuesta_unica UNIQUE (id_sala, id_jugador_sala, numero_ronda),
    CONSTRAINT fk_resp_sala 
        FOREIGN KEY (id_sala) REFERENCES salas(id_sala) ON DELETE CASCADE,
    CONSTRAINT fk_resp_jugador 
        FOREIGN KEY (id_jugador_sala) REFERENCES jugadores_sala(id_jugador_sala) ON DELETE CASCADE,
    CONSTRAINT fk_resp_pregunta 
        FOREIGN KEY (id_pregunta) REFERENCES preguntas(id_pregunta) ON DELETE CASCADE
);

--  Historial de partidas finalizadas
CREATE TABLE historial_partidas (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_sala INT NOT NULL,
    nombre_jugador VARCHAR(50) NOT NULL,
    posicion INT NOT NULL,
    puntaje_final INT NOT NULL,
    fecha_fin TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hist_sala 
        FOREIGN KEY (id_sala) REFERENCES salas(id_sala) ON DELETE CASCADE
);
INSERT INTO categorias (nombre)
VALUES ('Temporal');


