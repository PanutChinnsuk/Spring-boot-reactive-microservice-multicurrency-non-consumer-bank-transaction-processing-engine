
CREATE TABLE IF NOT EXISTS `customers` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `status` varchar(45) NOT NULL,
  `version` bigint NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_customers_user_id_idx` (`user_id`),
  CONSTRAINT `fk_customers_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);

LOCK TABLES `customers` WRITE;

INSERT IGNORE INTO `customers` VALUES ('TEST','TEST','ACTIVE_WITH_USER',0,'2026-03-04 13:30:09');

UNLOCK TABLES;
