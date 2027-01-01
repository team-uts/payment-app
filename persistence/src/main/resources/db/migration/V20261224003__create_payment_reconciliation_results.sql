CREATE TABLE IF NOT EXISTS `payment_reconciliation_results`
(
    id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
    target_date                 DATE                NOT NULL COMMENT 'target date',
    reconciliation_type         VARCHAR(32)         NOT NULL COMMENT 'reconciliation type (PG_PAYMENT, POINT_PAYMENT, REFUND)',
    ext_pay_provider            VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
    order_id                    BIGINT UNSIGNED     NOT NULL COMMENT 'order ID',
    paid_amount                 DECIMAL(15, 2)      DEFAULT 0.00   NULL COMMENT 'paid amount',
    ext_paid_amount             DECIMAL(15, 2)      DEFAULT 0.00   NULL COMMENT 'external paid amount',
    currency                    CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
    paid_count                  INT                 DEFAULT 0 NULL COMMENT 'paid count',
    ext_paid_count              INT                 DEFAULT 0 NULL COMMENT 'external paid count',
    payment_method_id           BIGINT UNSIGNED     NULL     COMMENT 'payment method ID',
    payment_method_type         VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
    created_at                  DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME            NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
