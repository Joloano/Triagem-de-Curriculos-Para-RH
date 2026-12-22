-- V5: acelera o ranking e a busca de candidaturas por vaga.
CREATE INDEX idx_candidatura_vaga_pontuacao ON candidatura (vaga_id, pontuacao DESC);
