
CREATE TABLE IF NOT EXISTS `account_overdrafts` (
  `id` varchar(255) NOT NULL,
  `account_id` varchar(255) NOT NULL,
  `amount` decimal(19,4) NOT NULL,
  `paid` decimal(19,4) NOT NULL,
  `status` varchar(45) NOT NULL,
  `overdrafted_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `transaction_id` varchar(255) DEFAULT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_account_overdrafts_account_id_idx` (`account_id`),
  KEY `fk_account_overdrafts_transaction_id_idx` (`transaction_id`),
  CONSTRAINT `fk_account_overdrafts_account_id` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `fk_account_overdrafts_transaction_id` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)
);

LOCK TABLES `account_overdrafts` WRITE;

INSERT IGNORE INTO `account_overdrafts` VALUES ('TEST','TEST',50.0000,0.0000,'UNPAID','2026-11-07 13:44:22',NULL,159),('TEST_EMPTY','TEST',1000.0000,0.0000,'UNPAID','2026-11-07 13:44:22','TEST_EMPTY_OVERDRAFT',0),('TEST_EMPTY2','TEST',500.0000,0.0000,'UNPAID','2026-11-07 13:44:22','TEST_EMPTY_OVERDRAFT',0),('TEST2','TEST',50.0000,0.0000,'UNPAID','2026-11-07 13:44:22',NULL,159);

UNLOCK TABLES;
