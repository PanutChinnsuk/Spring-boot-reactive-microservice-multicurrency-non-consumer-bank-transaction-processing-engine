

CREATE TABLE IF NOT EXISTS `customer_contact_verification_codes` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `code` varchar(45) NOT NULL,
  `verifying_contact_type` varchar(45) NOT NULL,
  `verifying` varchar(255) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `customer_contact_verification_codescol_UNIQUE` (`code`),
  KEY `fk_customer_contact_verification_codes_customer_Id_idx` (`customer_id`),
  CONSTRAINT `fk_customer_contact_verification_codes_customer_Id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
);


