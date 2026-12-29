-- Unidades que podem ser reservadas: quartos, chalés, vagas de estacionamento etc.
CREATE TABLE acomodacao (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome             VARCHAR(80)    NOT NULL,
    descricao        TEXT           NOT NULL,
    foto_url         VARCHAR(500),
    capacidade       INTEGER        NOT NULL,
    valor_diaria     NUMERIC(10, 2) NOT NULL,
    horario_checkin  TIME           NOT NULL DEFAULT '14:00',
    horario_checkout TIME           NOT NULL DEFAULT '10:00',
    situacao         VARCHAR(20)    NOT NULL DEFAULT 'ATIVA',
    criado_em        TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT uk_acomodacao_nome UNIQUE (nome),
    CONSTRAINT ck_acomodacao_capacidade CHECK (capacidade > 0),
    CONSTRAINT ck_acomodacao_valor_diaria CHECK (valor_diaria > 0),
    CONSTRAINT ck_acomodacao_situacao CHECK (situacao IN ('ATIVA', 'MANUTENCAO', 'INATIVA'))
);
