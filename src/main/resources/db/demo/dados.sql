-- Dados FICTICIOS, carregados apenas no perfil "demo". Pode rodar mais de uma vez.
INSERT INTO vaga (codigo, titulo, descricao, area, nivel, salario, experiencia_minima, escolaridade_minima, data_limite, aberta) VALUES
    ('DEMO-01', 'Desenvolvedor Java Pleno', 'Desenvolvimento de APIs REST com Spring Boot e PostgreSQL.', 'Tecnologia', 'PLENO', 7000.00, 3, 'SUPERIOR', NULL, TRUE),
    ('DEMO-02', 'Analista de RH Júnior', 'Apoio ao recrutamento e à integração de novos colaboradores.', 'Recursos Humanos', 'JUNIOR', 3500.00, 1, 'SUPERIOR', NULL, TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO candidato (nome, email, cpf, telefone, data_nascimento, escolaridade, anos_experiencia, pretensao_salarial, resumo) VALUES
    ('Ana Exemplo', 'ana@example.com', '123.456.789-09', '(55) 90000-0001', '1994-03-10', 'SUPERIOR', 5, 6800.00, 'Cinco anos com Java e Spring Boot.'),
    ('Bruno Exemplo', 'bruno@example.com', '987.654.321-00', '(55) 90000-0002', '1999-08-22', 'TECNICO', 2, 6000.00, 'Dois anos com desenvolvimento web.'),
    ('Carla Exemplo', 'carla@example.com', '246.813.579-28', '(55) 90000-0003', '1990-11-05', 'MESTRADO', 8, 9500.00, 'Liderança técnica e arquitetura de sistemas.')
ON CONFLICT DO NOTHING;

INSERT INTO candidatura (candidato_id, vaga_id, data_inscricao, etapa)
SELECT c.id, v.id, CURRENT_DATE, 'RECEBIDA'
FROM candidato c
CROSS JOIN vaga v
WHERE v.codigo = 'DEMO-01' AND c.email IN ('ana@example.com', 'bruno@example.com', 'carla@example.com')
ON CONFLICT DO NOTHING;
