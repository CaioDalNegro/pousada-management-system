-- Permite combinar igualdade (acomodacao_id) e intervalo de datas na mesma restrição GiST.
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE reserva (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    acomodacao_id       BIGINT         NOT NULL,
    hospede_id          BIGINT         NOT NULL,
    criado_por_id       BIGINT         NOT NULL,
    data_entrada        DATE           NOT NULL,
    data_saida          DATE           NOT NULL,
    quantidade_hospedes INTEGER        NOT NULL,
    -- Cópia do preço no momento da reserva: reajustes futuros não a afetam.
    valor_diaria        NUMERIC(10, 2) NOT NULL,
    status              VARCHAR(20)    NOT NULL DEFAULT 'CONFIRMADA',
    checkin_em          TIMESTAMPTZ,
    checkout_em         TIMESTAMPTZ,
    cancelada_em        TIMESTAMPTZ,
    motivo_cancelamento VARCHAR(255),
    observacoes         TEXT,
    criado_em           TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT fk_reserva_acomodacao FOREIGN KEY (acomodacao_id) REFERENCES acomodacao (id),
    CONSTRAINT fk_reserva_hospede FOREIGN KEY (hospede_id) REFERENCES hospede (id),
    CONSTRAINT fk_reserva_criado_por FOREIGN KEY (criado_por_id) REFERENCES funcionario (id),

    CONSTRAINT ck_reserva_periodo CHECK (data_saida > data_entrada),
    CONSTRAINT ck_reserva_quantidade_hospedes CHECK (quantidade_hospedes > 0),
    CONSTRAINT ck_reserva_valor_diaria CHECK (valor_diaria > 0),
    CONSTRAINT ck_reserva_status CHECK (status IN ('CONFIRMADA', 'HOSPEDADA', 'FINALIZADA', 'CANCELADA')),
    -- A data de cancelamento existe se, e somente se, a reserva estiver cancelada.
    CONSTRAINT ck_reserva_cancelamento CHECK ((status = 'CANCELADA') = (cancelada_em IS NOT NULL)),

    -- Impede duas reservas ativas da mesma acomodação em datas sobrepostas.
    -- '[)' inclui a entrada e exclui a saída, permitindo a troca de hóspedes no mesmo dia.
    CONSTRAINT ex_reserva_sem_sobreposicao EXCLUDE USING gist (
        acomodacao_id WITH =,
        daterange(data_entrada, data_saida, '[)') WITH &&
    ) WHERE (status IN ('CONFIRMADA', 'HOSPEDADA'))
);

-- Histórico de hospedagens de um hóspede.
CREATE INDEX ix_reserva_hospede ON reserva (hospede_id);
-- Chegadas e saídas do dia no painel.
CREATE INDEX ix_reserva_data_entrada ON reserva (data_entrada);
CREATE INDEX ix_reserva_data_saida ON reserva (data_saida);
