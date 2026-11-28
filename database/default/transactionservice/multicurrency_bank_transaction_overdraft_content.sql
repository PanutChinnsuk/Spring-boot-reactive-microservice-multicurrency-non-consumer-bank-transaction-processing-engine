
CREATE TABLE IF NOT EXISTS `transaction_overdraft_content` (
  `id` varchar(255) NOT NULL,
  `transaction_id` varchar(255) NOT NULL,
  `overdraft_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_transaction_overdraft_content_transaction_id_idx` (`transaction_id`),
  KEY `fk_transaction_overdraft_content_overdraft_id_idx` (`overdraft_id`),
  CONSTRAINT `fk_transaction_overdraft_content_overdraft_id` FOREIGN KEY (`overdraft_id`) REFERENCES `account_overdrafts` (`id`),
  CONSTRAINT `fk_transaction_overdraft_content_transaction_id` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)
);


LOCK TABLES `transaction_overdraft_content` WRITE;

INSERT IGNORE INTO `transaction_overdraft_content` VALUES ('TEST','TEST_EMPTY_OVERDRAFT','TEST_EMPTY'),('TEST2','TEST_EMPTY_OVERDRAFT','TEST_EMPTY2'),('TEST3','TEST_CANCEL_PROCESSED_WITH_OVERDRAFT_CONTENT','TEST_EMPTY'),('TEST4','TEST_CANCEL_PROCESSED_WITH_OVERDRAFT_CONTENT','TEST_EMPTY2'),('TEST5','TEST_CANCEL_HAS_EVERYTHING','TEST_EMPTY'),('TEST6','TEST_CANCEL_HAS_EVERYTHING','TEST_EMPTY2');

UNLOCK TABLES;
