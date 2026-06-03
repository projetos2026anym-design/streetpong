INSERT INTO usuario (uuid, nome, cpf, status, tipo_usuario, senha, senha_temporaria, email)
VALUES (RANDOM_UUID(), 'André Franco', '11085139999', 'A', 'A', '$2a$10$.ccPiUb0.dE.fq9sCJKP7uM9kKfwfy4t3ZHcrLyWMji8Z.rpf7Ziu', null, 'andrefranco001@gmail.com');

INSERT INTO usuario (uuid, nome, cpf, status, tipo_usuario, senha, senha_temporaria, email)
VALUES (RANDOM_UUID(), 'Nicolas Tamashiro', '110851399012', 'A', 'L', '$2a$10$.ccPiUb0.dE.fq9sCJKP7uM9kKfwfy4t3ZHcrLyWMji8Z.rpf7Ziu', null, 'nicolastamashiro@streetpongcom');

INSERT INTO usuario (uuid, nome, cpf, status, tipo_usuario, senha, senha_temporaria, email)
VALUES (RANDOM_UUID(), 'Gabriel Yuzo', '22074128802', 'A', 'P', '$2a$10$.ccPiUb0.dE.fq9sCJKP7uM9kKfwfy4t3ZHcrLyWMji8Z.rpf7Ziu', null, 'gabrielyuzo@streetpongcom');

INSERT INTO usuario (uuid, nome, cpf, status, tipo_usuario, senha, senha_temporaria, email)
VALUES (RANDOM_UUID(), 'Vinicius Zara', '33063117703', 'A', 'L', '$2a$10$.ccPiUb0.dE.fq9sCJKP7uM9kKfwfy4t3ZHcrLyWMji8Z.rpf7Ziu', null, 'viniciuszara@streetpongcom');

INSERT INTO usuario (uuid, nome, cpf, status, tipo_usuario, senha, senha_temporaria, email)
VALUES (RANDOM_UUID(), 'Guilherme Cabral', '44052106604', 'A', 'F', '$2a$10$.ccPiUb0.dE.fq9sCJKP7uM9kKfwfy4t3ZHcrLyWMji8Z.rpf7Ziu', null, 'guilhermecabral@streetpongcom');

-- -------------------------------------------------------
-- Aulas — agenda de exemplo (semana de 01/06/2026)
-- Professor padrão: Gabriel Yuzo (tipo P)
-- -------------------------------------------------------

-- Segunda 01/06
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-01 18:30:00', 75, 8, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-01 19:30:00', 75, 10, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-01 20:45:00', 75, 6, 'A');

-- Terça 02/06 — personals sem professor definido
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), null, TIMESTAMP '2026-06-02 18:30:00', 60, 1, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), null, TIMESTAMP '2026-06-02 19:30:00', 60, 1, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), null, TIMESTAMP '2026-06-02 20:00:00', 60, 2, 'A');

-- Quarta 03/06
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-03 18:30:00', 75, 10, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-03 19:30:00', 75, 8, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-03 20:45:00', 75, 6, 'A');

-- Quinta 04/06 — personals sem professor definido
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), null, TIMESTAMP '2026-06-04 18:30:00', 60, 1, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), null, TIMESTAMP '2026-06-04 19:30:00', 60, 1, 'A');

-- Sexta 05/06
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-05 18:30:00', 75, 10, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-05 19:30:00', 75, 8, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-05 20:45:00', 75, 6, 'A');

-- Sábado 06/06
INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-06 09:00:00', 90, 12, 'A');

INSERT INTO aula (uuid, uuid_professor, data_hora, duracao_minutos, capacidade, status)
VALUES (RANDOM_UUID(), (SELECT uuid FROM usuario WHERE email = 'gabrielyuzo@streetpongcom'), TIMESTAMP '2026-06-06 10:30:00', 90, 10, 'A');

-- -------------------------------------------------------
-- Produtos
-- -------------------------------------------------------

-- Bebidas
INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Água Mineral 500ml', 3.00, 50, 'B', 'A');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Refrigerante Lata 350ml', 6.00, 30, 'B', 'A');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Suco de Laranja Natural 300ml', 8.00, 15, 'B', 'A', 'Espremido na hora, sem adição de açúcar');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Energético 473ml', 12.00, 20, 'B', 'A');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Água de Coco 330ml', 7.00, 0, 'B', 'A');

-- Materiais
INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Raquete Donic Alltec', 189.90, 8, 'M', 'A', 'Raquete entry-level ideal para iniciantes');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Bolas 3 Estrelas — Pack com 6', 45.00, 25, 'M', 'A', 'Bolas aprovadas ITTF, pack com 6 unidades');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Borracha Butterfly Sriver', 120.00, 5, 'M', 'A', 'Borracha clássica para jogadores intermediários');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Protetor de Borda', 18.00, 0, 'M', 'A', 'Protetor lateral para mesa oficial');

-- Outros
INSERT INTO produto (uuid, nome, preco, estoque, categoria, status, descricao)
VALUES (RANDOM_UUID(), 'Camiseta StreetPong', 59.90, 12, 'O', 'A', 'Camiseta oficial dry-fit, disponível em P/M/G/GG');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Toalha de Mesa', 22.00, 7, 'O', 'A');

INSERT INTO produto (uuid, nome, preco, estoque, categoria, status)
VALUES (RANDOM_UUID(), 'Cordão de Identificação', 5.00, 40, 'O', 'A');
