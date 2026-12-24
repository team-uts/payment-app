CREATE TABLE IF NOT EXISTS `payment_reconciliation_transactions`
(
  id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
  target_date                 DATE                NOT NULL COMMENT 'target date',
  ext_pay_provider            VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
  ext_pay_transaction_id      VARCHAR(64)         NOT NULL COMMENT 'external pay transaction ID',
  amount                      DECIMAL(15, 2)      NOT NULL COMMENT 'pg transaction amount',
  ext_pay_transacted_at       DATETIME(6)         NOT NULL COMMENT 'external pay transacted at',
  payment_id                  BIGINT UNSIGNED     NOT NULL COMMENT 'payment ID',
  status                      VARCHAR(32)         NOT NULL COMMENT 'payment status',
  payment_method_id           BIGINT UNSIGNED     NULL     COMMENT 'payment method ID',
  payment_method_type         VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
  service_type                VARCHAR(32)         NOT NULL COMMENT 'app service type',
  payment_type                VARCHAR(32)         NOT NULL COMMENT 'payment type',
  currency                    CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
  seq                         INT UNSIGNED        NOT NULL COMMENT 'payment transaction sequence',
  created_at                  DATETIME(6)         NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at                  DATETIME(6)         NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
