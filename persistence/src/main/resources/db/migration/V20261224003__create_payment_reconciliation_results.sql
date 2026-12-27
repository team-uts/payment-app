CREATE TABLE IF NOT EXISTS `payment_reconciliation_results`
(
  id                          BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
  target_date                 DATE                NOT NULL COMMENT 'target date',
  order_id                    BIGINT UNSIGNED     NOT NULL COMMENT 'order ID',
  payment_method_id           BIGINT UNSIGNED     NULL     COMMENT 'payment method ID',
  payment_method_type         VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
  created_at                  DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at                  DATETIME            NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
