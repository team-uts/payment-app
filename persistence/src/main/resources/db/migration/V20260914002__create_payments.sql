CREATE TABLE IF NOT EXISTS `payments`
(
    id                      BIGINT UNSIGNED     NOT NULL AUTO_INCREMENT    PRIMARY  KEY,
    order_id                BIGINT UNSIGNED     NOT NULL COMMENT 'order ID',
    ext_order_no            VARCHAR(64)         NOT NULL COMMENT 'external order number',
    member_id               BIGINT UNSIGNED     NOT NULL COMMENT 'member ID',

    service_type            VARCHAR(32)         NOT NULL COMMENT 'app service type',
    payment_type            VARCHAR(32)         NOT NULL COMMENT 'payment type',
    status                  VARCHAR(32)         NOT NULL COMMENT 'payment status',

    pay_amount              DECIMAL(15, 2)      NOT NULL COMMENT 'actual payment amount through pg',
    point_amount            DECIMAL(15, 2)      NOT NULL COMMENT 'point payment amount used',
    currency                CHAR(3)             NOT NULL COMMENT 'currency type (AUD)',

    payment_method_id       BIGINT UNSIGNED     NULL     COMMENT 'stored payment method',
    payment_method_type     VARCHAR(32)         NOT NULL COMMENT 'payment method (CARD)',
    ext_pay_provider        VARCHAR(32)         NOT NULL COMMENT 'external pay provider',
    pay_completed_at        DATETIME(6)         NULL     COMMENT 'app pay completed at',

    outbox_event_id         BIGINT UNSIGNED     NULL     COMMENT 'associated outbox event ID',

    created_at              DATETIME(6)         NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)         NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX ix_p_orderid ON payments (order_id);
CREATE INDEX ix_p_memberid ON payments (member_id);
