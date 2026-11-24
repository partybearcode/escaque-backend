SELECT VERSION() AS version, DATABASE() AS base_datos, CURRENT_USER() AS usuario;
SHOW TABLES;

INSERT INTO usuario (nombre_usuario, email, hash_contrasena)
VALUES ('prueba_sgbd', 'prueba@sgbd.local', 'sin_hash_solo_prueba');
SELECT id, nombre_usuario, rol, rating, nivel_preferido FROM usuario WHERE nombre_usuario = 'prueba_sgbd';

INSERT INTO coleccion (nombre, descripcion, publica, autor_id)
SELECT 'Prueba de alta', 'Creada desde el cliente de MariaDB', FALSE, id
FROM usuario WHERE nombre_usuario = 'prueba_sgbd';
SELECT id, nombre, publica, autor_id FROM coleccion WHERE nombre = 'Prueba de alta';

DELETE FROM coleccion WHERE nombre = 'Prueba de alta';
SELECT COUNT(*) AS colecciones_de_prueba FROM coleccion WHERE nombre = 'Prueba de alta';

INSERT INTO coleccion (nombre, descripcion, publica, autor_id)
SELECT 'Repaso de mates', 'CRUD desde el cliente de MariaDB', TRUE, id
FROM usuario WHERE nombre_usuario = 'prueba_sgbd';
SET @col = (SELECT id FROM coleccion WHERE nombre = 'Repaso de mates');

INSERT INTO coleccion_puzzle (coleccion_id, puzzle_id, orden)
SELECT @col, pt.puzzle_id, ROW_NUMBER() OVER (ORDER BY pt.puzzle_id)
FROM puzzle_tema pt JOIN tema t ON t.id = pt.tema_id
WHERE t.codigo = 'mate_en_1'
ORDER BY pt.puzzle_id
LIMIT 3;

SELECT c.nombre AS coleccion, cp.orden, p.id AS puzzle, p.rating, cp.nota
FROM coleccion c
JOIN coleccion_puzzle cp ON cp.coleccion_id = c.id
JOIN puzzle p ON p.id = cp.puzzle_id
WHERE c.id = @col
ORDER BY cp.orden;

UPDATE coleccion SET nombre = 'Repaso de mates en 1' WHERE id = @col;
UPDATE coleccion_puzzle SET nota = 'Mirar la diagonal' WHERE coleccion_id = @col AND orden = 1;
SELECT c.nombre AS coleccion, cp.orden, cp.puzzle_id, cp.nota
FROM coleccion c JOIN coleccion_puzzle cp ON cp.coleccion_id = c.id
WHERE c.id = @col ORDER BY cp.orden;

SET @quitado = (SELECT puzzle_id FROM coleccion_puzzle WHERE coleccion_id = @col AND orden = 3);
DELETE FROM coleccion_puzzle WHERE coleccion_id = @col AND orden = 3;
SELECT COUNT(*) AS puzzles_en_coleccion FROM coleccion_puzzle WHERE coleccion_id = @col;
SELECT COUNT(*) AS sigue_el_puzzle FROM puzzle WHERE id = @quitado;

INSERT INTO coleccion_puzzle (coleccion_id, puzzle_id, orden) VALUES (@col, @quitado, 0);
INSERT INTO coleccion_puzzle (coleccion_id, puzzle_id, orden)
SELECT coleccion_id, puzzle_id, 9 FROM coleccion_puzzle WHERE coleccion_id = @col AND orden = 1;
INSERT INTO coleccion_puzzle (coleccion_id, puzzle_id, orden) VALUES (@col, 999999, 5);
INSERT INTO usuario (nombre_usuario, email, hash_contrasena) VALUES ('otro', 'prueba@sgbd.local', 'x');
INSERT INTO coleccion (nombre, publica, autor_id) VALUES ('Oficial privada', FALSE, NULL);

DELETE FROM usuario WHERE nombre_usuario = 'prueba_sgbd';
SELECT
  (SELECT COUNT(*) FROM usuario WHERE nombre_usuario = 'prueba_sgbd') AS usuarios,
  (SELECT COUNT(*) FROM coleccion WHERE id = @col) AS colecciones,
  (SELECT COUNT(*) FROM coleccion_puzzle WHERE coleccion_id = @col) AS filas_coleccion_puzzle;
