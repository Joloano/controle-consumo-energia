CREATE TABLE usuario (
    id     BIGSERIAL     PRIMARY KEY,
    nome   VARCHAR(80)   NOT NULL,
    login  VARCHAR(50)   NOT NULL,
    senha  VARCHAR(255)  NOT NULL,
    perfil VARCHAR(20)   NOT NULL,
    CONSTRAINT uk_usuario_login UNIQUE (login)
);

-- Usuários iniciais. As senhas são guardadas com BCrypt:
--   admin   / admin123  (perfil ADMIN)
--   usuario / user123   (perfil USUARIO)
INSERT INTO usuario (nome, login, senha, perfil) VALUES
    ('Administrador', 'admin',   '$2a$10$FZ1mUUq3MNU8ZrTizmbCeen02o2YisWKfr3vaMhtY5PKuQ1soKFva', 'ADMIN'),
    ('Usuário Padrão', 'usuario', '$2a$10$U4mADporenggeJo5l.qgGebltafwWptOkx5yJofk1fr2Cp5VPN2HG', 'USUARIO');
