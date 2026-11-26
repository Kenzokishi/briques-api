-- Peças e kits em estoque. Um item pode entrar por compra, como parte de pagamento (rolo)
-- ou como peça de um kit desmontado.
CREATE TABLE item (
    id               BIGSERIAL PRIMARY KEY,
    nome             VARCHAR(120)   NOT NULL,
    categoria        VARCHAR(40)    NOT NULL,
    custo            NUMERIC(12, 2) NOT NULL CHECK (custo >= 0),
    status           VARCHAR(20)    NOT NULL DEFAULT 'EM_ESTOQUE',
    origem           VARCHAR(20)    NOT NULL DEFAULT 'COMPRA',
    data_entrada     DATE           NOT NULL DEFAULT CURRENT_DATE,
    kit_origem_id    BIGINT REFERENCES item (id),
    venda_origem_id  BIGINT,
    observacao       VARCHAR(500)
);

CREATE INDEX idx_item_status ON item (status);

CREATE TABLE venda (
    id        BIGSERIAL PRIMARY KEY,
    item_id   BIGINT         NOT NULL UNIQUE REFERENCES item (id),
    valor     NUMERIC(12, 2) NOT NULL CHECK (valor > 0),
    taxas     NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (taxas >= 0),
    data      DATE           NOT NULL,
    cliente   VARCHAR(100)
);

CREATE INDEX idx_venda_data ON venda (data);

-- Itens recebidos como rolo guardam de qual venda vieram.
ALTER TABLE item ADD CONSTRAINT fk_item_venda_origem FOREIGN KEY (venda_origem_id) REFERENCES venda (id);

-- Pagamentos em dinheiro de uma venda (à vista ou parcelas do fiado).
CREATE TABLE pagamento (
    id        BIGSERIAL PRIMARY KEY,
    venda_id  BIGINT         NOT NULL REFERENCES venda (id),
    valor     NUMERIC(12, 2) NOT NULL CHECK (valor > 0),
    data      DATE           NOT NULL
);

CREATE INDEX idx_pagamento_venda ON pagamento (venda_id);
