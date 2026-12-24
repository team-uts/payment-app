CREATE TABLE IF NOT EXISTS `payment_reconciliation_discrepancies`
(
  id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
  member_id                   BIGINT UNSIGNED     NOT NULL COMMENT 'member ID',
  payment_id                  BIGINT UNSIGNED     NOT NULL COMMENT 'payment ID',
  order_id                    BIGINT UNSIGNED     NOT NULL COMMENT 'order ID',
  payment_method_id           BIGINT UNSIGNED     NULL     COMMENT 'payment method ID',
  payment_method_type         VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
  service_type                VARCHAR(32)         NOT NULL COMMENT 'app service type',
  payment_type                VARCHAR(32)         NOT NULL COMMENT 'payment type',
  amount                      DECIMAL(15, 2)      NOT NULL COMMENT 'payment transaction totalAmount',
  currency                    CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
  ext_pay_provider            VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
  ext_pay_transaction_id      VARCHAR(64)         NULL     COMMENT 'external pay transaction ID',
  ext_pay_completed_at        DATETIME(6)         NULL     COMMENT 'external pay completed at',
  status                      VARCHAR(32)         NOT NULL COMMENT 'payment status',
  seq                         INT UNSIGNED        NOT NULL COMMENT 'payment transaction sequence',
  created_at                  DATETIME(6)         NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at                  DATETIME(6)         NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
