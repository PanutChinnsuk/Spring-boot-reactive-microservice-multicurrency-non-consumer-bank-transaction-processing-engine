
CREATE TABLE IF NOT EXISTS `customer_user_activation_codes` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `code` varchar(255) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `version` bigint NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code_UNIQUE` (`code`),
  KEY `fk_customer_user_activation_codes_customer_id_idx` (`customer_id`),
  CONSTRAINT `fk_customer_user_activation_codes_customer_id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
);
