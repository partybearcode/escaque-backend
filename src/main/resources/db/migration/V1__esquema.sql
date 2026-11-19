CREATE TABLE usuario (
    id                BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario    VARCHAR(30)  NOT NULL UNIQUE,
    email             VARCHAR(120) NOT NULL UNIQUE,
    hash_contrasena   VARCHAR(100) NOT NULL,
    rol               VARCHAR(10)  NOT NULL DEFAULT 'JUGADOR',
    rating            INT          NOT NULL DEFAULT 1200,
    xp                INT          NOT NULL DEFAULT 0,
    racha_actual      INT          NOT NULL DEFAULT 0,
    racha_maxima      INT          NOT NULL DEFAULT 0,
    ultimo_dia_jugado DATE,
    avatar_url        VARCHAR(255),
    creado_en         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_usuario_rol    CHECK (rol IN ('JUGADOR', 'ADMIN')),
    CONSTRAINT ck_usuario_rating CHECK (rating BETWEEN 100 AND 3500),
    CONSTRAINT ck_usuario_xp     CHECK (xp >= 0),
    CONSTRAINT ck_usuario_racha  CHECK (racha_actual >= 0 AND racha_maxima >= racha_actual)
);

CREATE TABLE tema (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(30)  NOT NULL UNIQUE,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(255),
    icono_url   VARCHAR(255)
);

CREATE TABLE puzzle (
    id        BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fen       VARCHAR(100) NOT NULL,
    solucion  VARCHAR(400) NOT NULL,
    rating    INT          NOT NULL DEFAULT 1200,
    fuente    VARCHAR(100),
    creado_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_puzzle_posicion UNIQUE (fen, solucion),
    CONSTRAINT ck_puzzle_rating CHECK (rating BETWEEN 100 AND 3500),
    INDEX ix_puzzle_rating (rating)
);

CREATE TABLE puzzle_tema (
    puzzle_id BIGINT NOT NULL,
    tema_id   BIGINT NOT NULL,
    PRIMARY KEY (puzzle_id, tema_id),
    CONSTRAINT fk_puzzle_tema_puzzle FOREIGN KEY (puzzle_id) REFERENCES puzzle (id) ON DELETE CASCADE,
    CONSTRAINT fk_puzzle_tema_tema   FOREIGN KEY (tema_id)   REFERENCES tema (id)   ON DELETE CASCADE
);

CREATE TABLE coleccion (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(80)  NOT NULL,
    descripcion    VARCHAR(500),
    imagen_url     VARCHAR(255),
    publica        BOOLEAN      NOT NULL DEFAULT FALSE,
    autor_id       BIGINT,
    creada_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizada_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_coleccion_autor FOREIGN KEY (autor_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT ck_oficial_publica CHECK (autor_id IS NOT NULL OR publica)
);

CREATE TABLE coleccion_puzzle (
    coleccion_id BIGINT       NOT NULL,
    puzzle_id    BIGINT       NOT NULL,
    orden        INT          NOT NULL,
    nota         VARCHAR(200),
    anadido_en   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (coleccion_id, puzzle_id),
    CONSTRAINT fk_coleccion_puzzle_coleccion FOREIGN KEY (coleccion_id) REFERENCES coleccion (id) ON DELETE CASCADE,
    CONSTRAINT fk_coleccion_puzzle_puzzle    FOREIGN KEY (puzzle_id)    REFERENCES puzzle (id)    ON DELETE CASCADE,
    CONSTRAINT ck_coleccion_puzzle_orden CHECK (orden >= 1)
);

CREATE TABLE intento (
    id             BIGINT   NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id     BIGINT   NOT NULL,
    puzzle_id      BIGINT   NOT NULL,
    resuelto       BOOLEAN  NOT NULL,
    fallos         INT      NOT NULL DEFAULT 0,
    pistas         INT      NOT NULL DEFAULT 0,
    segundos       INT      NOT NULL,
    rating_antes   INT      NOT NULL,
    rating_despues INT      NOT NULL,
    xp_ganada      INT      NOT NULL DEFAULT 0,
    realizado_en   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_intento_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_intento_puzzle  FOREIGN KEY (puzzle_id)  REFERENCES puzzle (id)  ON DELETE CASCADE,
    CONSTRAINT ck_intento_valores CHECK (fallos >= 0 AND pistas >= 0 AND segundos >= 0 AND xp_ganada >= 0),
    INDEX ix_intento_usuario_fecha (usuario_id, realizado_en)
);

CREATE TABLE logro (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo        VARCHAR(30)  NOT NULL UNIQUE,
    nombre        VARCHAR(50)  NOT NULL,
    descripcion   VARCHAR(255) NOT NULL,
    icono_url     VARCHAR(255),
    tipo          VARCHAR(20)  NOT NULL,
    umbral        INT          NOT NULL,
    xp_recompensa INT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_logro_tipo   CHECK (tipo IN ('RESUELTOS', 'RACHA', 'RATING')),
    CONSTRAINT ck_logro_umbral CHECK (umbral > 0 AND xp_recompensa >= 0)
);

CREATE TABLE usuario_logro (
    usuario_id    BIGINT   NOT NULL,
    logro_id      BIGINT   NOT NULL,
    conseguido_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (usuario_id, logro_id),
    CONSTRAINT fk_usuario_logro_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_logro_logro   FOREIGN KEY (logro_id)   REFERENCES logro (id)   ON DELETE CASCADE
);
