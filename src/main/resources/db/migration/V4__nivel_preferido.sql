ALTER TABLE usuario ADD COLUMN nivel_preferido VARCHAR(10) NOT NULL DEFAULT 'FACIL';
ALTER TABLE usuario ADD CONSTRAINT ck_usuario_nivel_preferido CHECK (nivel_preferido IN ('FACIL', 'MEDIA', 'DIFICIL'));
