-- Hóspede responsável pela reserva. Não possui acesso ao sistema.
CREATE TABLE hospede (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome      VARCHAR(120) NOT NULL,
    -- CPF ou passaporte, gravado sem pontuação pela aplicação.
    documento VARCHAR(20)  NOT NULL,
    telefone  VARCHAR(20)  NOT NULL,
    email     VARCHAR(160),
    criado_em TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uk_hospede_documento UNIQUE (documento)
);
