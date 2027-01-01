CREATE TABLE IF NOT EXISTS `payment_reconciliation_transactions`
(
    id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
    target_date                 DATE                NOT NULL COMMENT 'target date',
    ext_pay_provider            VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
    transaction_type            VARCHAR(32)         NOT NULL COMMENT 'transaction type (PAYMENT, REFUND)',
    amount                      DECIMAL(15, 2)      NOT NULL COMMENT 'pg transaction amount',
    currency                    CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
    ext_transaction_id          VARCHAR(64)         NOT NULL COMMENT 'external transaction ID',
    ext_transacted_at           DATETIME(6)         NOT NULL COMMENT 'external transacted at',
    payment_id                  BIGINT UNSIGNED     NOT NULL COMMENT 'payment ID',
    ext_order_no                VARCHAR(64)         NOT NULL COMMENT 'external order number',
    transaction_status          VARCHAR(32)         NOT NULL COMMENT 'external transaction status',
    created_at                  DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME            NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX ix_prt_targetdate ON payment_reconciliation_transactions (target_date);
CREATE INDEX ix_prt_extpaytransactedat ON payment_reconciliation_transactions (ext_transacted_at);
