-- Sessões abertas no painel. Apagar a linha encerra a sessão.
CREATE TABLE sessao (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    funcionario_id BIGINT      NOT NULL,
    -- SHA-256 do token: quem ler o banco não consegue usar a sessão.
    token_hash     VARCHAR(64) NOT NULL,
    expira_em      TIMESTAMPTZ NOT NULL,
    criado_em      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT uk_sessao_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_sessao_funcionario FOREIGN KEY (funcionario_id) REFERENCES funcionario (id)
);

CREATE INDEX ix_sessao_funcionario ON sessao (funcionario_id);
