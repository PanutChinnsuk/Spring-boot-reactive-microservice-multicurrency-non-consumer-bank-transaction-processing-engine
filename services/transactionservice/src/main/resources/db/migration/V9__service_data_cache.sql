

CREATE TABLE IF NOT EXISTS `transaction_fx_rate_service_fallback` (
  `id` varchar(255) NOT NULL,
    `base_currency` varchar(45) NOT NULL,
    `quote_currency` varchar(45) NOT NULL,
    `bid_rate` decimal(19,8) NOT NULL,
    `ask_rate` decimal(19,8) NOT NULL,
    `mid_rate` decimal(19,8) NOT NULL,
    `treasury_rate` decimal(19,8) NOT NULL,
    `timestamp` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `cache_version` bigint NOT NULL,
    `expires_at` timestamp NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `id_UNIQUE` (`id`),
    UNIQUE KEY `timestamp_UNIQUE` (`timestamp`)
);
