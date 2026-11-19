INSERT INTO tema (codigo, nombre, descripcion) VALUES
 ('mate_en_1',  'Mate en 1',       'Da mate en una jugada'),
 ('mate_en_2',  'Mate en 2',       'Da mate en dos jugadas'),
 ('mate_en_3',  'Mate en 3',       'Da mate en tres jugadas'),
 ('mate_largo', 'Mate en 4 o más', 'Combinaciones de mate largas'),
 ('ventaja',    'Ganar material',  'La solución no da mate: gana material o posición'),
 ('sacrificio', 'Sacrificio',      'La solución entrega material'),
 ('promocion',  'Promoción',       'La solución corona un peón'),
 ('final',      'Final',           'Quedan pocas piezas en el tablero');

INSERT INTO logro (codigo, nombre, descripcion, tipo, umbral, xp_recompensa) VALUES
 ('RESUELTOS_1',   'Primer movimiento', 'Resuelve tu primer puzzle', 'RESUELTOS', 1,    20),
 ('RESUELTOS_100', 'Centenario',        'Resuelve 100 puzzles',      'RESUELTOS', 100,  200),
 ('RACHA_7',       'Semana perfecta',   'Juega 7 días seguidos',     'RACHA',     7,    100),
 ('RACHA_30',      'Constancia',        'Juega 30 días seguidos',    'RACHA',     30,   500),
 ('RATING_1500',   'Buen ojo',          'Alcanza 1500 de rating',    'RATING',    1500, 200),
 ('RATING_1800',   'Táctico',           'Alcanza 1800 de rating',    'RATING',    1800, 500);
