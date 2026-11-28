
CREATE TABLE IF NOT EXISTS `customer_emails` (
  `id` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `verified` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_id_UNIQUE` (`id`),
  UNIQUE KEY `email_UNIQUE` (`email`),
  CONSTRAINT `fk_customer_emails_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);

LOCK TABLES `customer_emails` WRITE;

INSERT IGNORE INTO `customer_emails` VALUES ('TEST','TEST@gmail.com',0,0);

UNLOCK TABLES;
