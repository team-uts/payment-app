CREATE TABLE IF NOT EXISTS `payment_transactions`
(
    id                      BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
    member_id               BIGINT UNSIGNED     NOT NULL COMMENT 'member ID',
    payment_id              BIGINT UNSIGNED     NOT NULL COMMENT 'payment ID',
    order_id                BIGINT UNSIGNED     NOT NULL COMMENT 'order ID',
    ext_order_no            VARCHAR(64)         NOT NULL COMMENT 'external order number',
    payment_method_id       BIGINT UNSIGNED     NULL     COMMENT 'payment method ID',
    payment_method_type     VARCHAR(32)         NOT NULL COMMENT 'payment method type (CARD/BANK_ACCOUNT/PAYPAL/APPLEPAY)',
    service_type            VARCHAR(32)         NOT NULL COMMENT 'app service type',
    payment_type            VARCHAR(32)         NOT NULL COMMENT 'payment type',
    amount                  DECIMAL(15, 2)      NOT NULL COMMENT 'payment transaction totalAmount',
    currency                CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',
    ext_pay_provider        VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
    ext_pay_transaction_id  VARCHAR(64)         NULL     COMMENT 'external pay transaction ID',
    ext_response_code       VARCHAR(255)        NULL     COMMENT 'external response code',
    ext_error_code          VARCHAR(255)        NULL     COMMENT 'external error code',
    ext_error_message       VARCHAR(255)        NULL     COMMENT 'external error message',
    pay_completed_at        DATETIME(6)         NULL     COMMENT 'app pay completed at',
    pg_reconciled_at        DATETIME(6)         NULL     COMMENT 'external pg completed at for reconciliation',
    detail_message          VARCHAR(255)        NULL     COMMENT 'detail message',
    status                  VARCHAR(32)         NOT NULL COMMENT 'payment status',
    seq_type                VARCHAR(32)         NOT NULL COMMENT 'payment transaction sequence',
    created_at              DATETIME(6)         NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)         NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX ix_pt_memberid ON payment_transactions (member_id);
CREATE INDEX ix_pt_paymentid ON payment_transactions (payment_id);
CREATE INDEX ix_pt_orderid ON payment_transactions (order_id);
