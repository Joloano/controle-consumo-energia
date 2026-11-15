-- Dados de exemplo para explorar a API logo apos subir a aplicacao.
-- Adicionais de bandeira seguem os valores de referencia da ANEEL (R$ por kWh).

INSERT INTO tarifa (nome, valor_kwh, bandeira, adicional_bandeira) VALUES
    ('RGE Sul - Residencial B1',     0.85000, 'AMARELA',            0.01885),
    ('CEEE Equatorial - Residencial', 0.79000, 'VERDE',              0.00000),
    ('Enel SP - Residencial',        0.82000, 'VERMELHA_PATAMAR_1', 0.04463);

INSERT INTO residencia (nome, endereco, cidade, uf, numero_moradores, tarifa_id) VALUES
    ('Casa da Familia Silva', 'Rua das Acacias, 120', 'Santa Maria', 'RS', 4,
        (SELECT id FROM tarifa WHERE nome = 'RGE Sul - Residencial B1')),
    ('Apartamento Centro', 'Av. Rio Branco, 850, ap. 302', 'Santa Maria', 'RS', 2,
        (SELECT id FROM tarifa WHERE nome = 'RGE Sul - Residencial B1')),
    ('Casa de Praia', 'Rua das Gaivotas, 45', 'Torres', 'RS', NULL,
        (SELECT id FROM tarifa WHERE nome = 'CEEE Equatorial - Residencial'));

INSERT INTO aparelho (nome, potencia_watts, categoria, residencia_id) VALUES
    ('Chuveiro eletrico', 5500, 'HIGIENE',
        (SELECT id FROM residencia WHERE nome = 'Casa da Familia Silva')),
    ('Geladeira', 150, 'COZINHA',
        (SELECT id FROM residencia WHERE nome = 'Casa da Familia Silva')),
    ('Ar-condicionado 12000 BTU', 1400, 'CLIMATIZACAO',
        (SELECT id FROM residencia WHERE nome = 'Casa da Familia Silva')),
    ('Televisao 50 polegadas', 120, 'ENTRETENIMENTO',
        (SELECT id FROM residencia WHERE nome = 'Casa da Familia Silva')),
    ('Notebook', 65, 'ENTRETENIMENTO',
        (SELECT id FROM residencia WHERE nome = 'Apartamento Centro')),
    ('Micro-ondas', 1200, 'COZINHA',
        (SELECT id FROM residencia WHERE nome = 'Apartamento Centro'));

INSERT INTO uso (aparelho_id, data_uso, horas, observacao) VALUES
    ((SELECT id FROM aparelho WHERE nome = 'Chuveiro eletrico'),         DATE '2026-11-01', 0.75, 'Quatro banhos'),
    ((SELECT id FROM aparelho WHERE nome = 'Chuveiro eletrico'),         DATE '2026-11-02', 0.50, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Chuveiro eletrico'),         DATE '2026-11-03', 0.75, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Geladeira'),                 DATE '2026-11-01', 24.00, 'Ligada o dia todo'),
    ((SELECT id FROM aparelho WHERE nome = 'Geladeira'),                 DATE '2026-11-02', 24.00, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Geladeira'),                 DATE '2026-11-03', 24.00, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Ar-condicionado 12000 BTU'), DATE '2026-11-01', 6.00, 'Noite quente'),
    ((SELECT id FROM aparelho WHERE nome = 'Ar-condicionado 12000 BTU'), DATE '2026-11-02', 8.00, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Televisao 50 polegadas'),    DATE '2026-11-01', 5.00, NULL),
    ((SELECT id FROM aparelho WHERE nome = 'Televisao 50 polegadas'),    DATE '2026-10-28', 4.00, 'Uso do mes anterior'),
    ((SELECT id FROM aparelho WHERE nome = 'Notebook'),                  DATE '2026-11-03', 9.00, 'Home office'),
    ((SELECT id FROM aparelho WHERE nome = 'Micro-ondas'),               DATE '2026-11-03', 0.25, NULL);
