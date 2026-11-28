
CREATE TABLE IF NOT EXISTS `customer_phones` (
  `id` varchar(255) NOT NULL,
  `phone` varchar(50) NOT NULL,
  `verified` tinyint(1) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `phone_UNIQUE` (`phone`),
  CONSTRAINT `fk_customer_phones_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);

LOCK TABLES `customer_phones` WRITE;

INSERT IGNORE INTO `customer_phones` VALUES ('TEST','TEST',0,0);

UNLOCK TABLES;
