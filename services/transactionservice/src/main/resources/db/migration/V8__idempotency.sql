

CREATE TABLE IF NOT EXISTS `transaction_service_idempotency` (
  `id` varchar(255) NOT NULL,
  `content` JSON,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)
);
