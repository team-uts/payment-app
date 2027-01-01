CREATE TABLE IF NOT EXISTS `payment_reconciliation_discrepancies`
(
    id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
    target_date                 DATE                NOT NULL COMMENT 'target date',
    result_type                 VARCHAR(32)         NOT NULL COMMENT 'result type (STRIPE, POINT)',
    reconciliation_type         VARCHAR(32)         NOT NULL COMMENT 'reconciliation type (PG_PAYMENT, POINT_PAYMENT, REFUND)',
    service_type                VARCHAR(32)         NOT NULL COMMENT 'app service type',
    member_id                   BIGINT UNSIGNED     NOT NULL COMMENT 'member ID',
    payment_id                  BIGINT UNSIGNED     NOT NULL COMMENT 'payment ID',
    amount                      DECIMAL(15, 2)      NOT NULL COMMENT 'payment transaction totalAmount',
    currency                    CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
    payment_method_type         VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
    ext_pay_provider            VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
    ext_pay_transaction_id      VARCHAR(64)         NULL     COMMENT 'external pay transaction ID',
    pay_completed_at            DATETIME(6)         NULL     COMMENT 'pay completed at',
    created_at                  DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME            NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
