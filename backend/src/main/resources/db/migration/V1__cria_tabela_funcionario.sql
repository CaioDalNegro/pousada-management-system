-- Pessoas da equipe com acesso ao painel interno.
CREATE TABLE funcionario (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil     VARCHAR(20)  NOT NULL,
    -- Funcionários são desativados, nunca excluídos, para preservar o histórico.
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em  TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT ck_funcionario_perfil CHECK (perfil IN ('ADMIN', 'RECEPCIONISTA'))
);

-- Impede o mesmo e-mail com variação de maiúsculas (Ana@x.com e ana@x.com).
CREATE UNIQUE INDEX uk_funcionario_email ON funcionario (lower(email));
