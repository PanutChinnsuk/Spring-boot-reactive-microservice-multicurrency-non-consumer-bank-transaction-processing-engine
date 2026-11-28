


CREATE TABLE IF NOT EXISTS `transaction_lines` (
  `id` varchar(255) NOT NULL,
  `transaction_id` varchar(255) NOT NULL,
  `account_id` varchar(255) NOT NULL,
  `direction` varchar(45) NOT NULL,
  `based_amount` decimal(19,4) NOT NULL,
  `converted_amount` decimal(19,4) NOT NULL,
  `ledger_account_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_transaction_lines_transaction_id_idx` (`transaction_id`),
  KEY `fk_transaction_lines_account_id_idx` (`account_id`),
  KEY `fk_transaction_lines_ledger_account_id_idx` (`ledger_account_id`),
  CONSTRAINT `fk_transaction_lines_account_id` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `fk_transaction_lines_ledger_account_id` FOREIGN KEY (`ledger_account_id`) REFERENCES `transaction_ledger_accounts` (`id`),
  CONSTRAINT `fk_transaction_lines_transaction_id` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)
);


LOCK TABLES `transaction_lines` WRITE;

INSERT IGNORE INTO `transaction_lines` VALUES ('TEST','TEST_NO_ASSET_EXPENSE','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST_28','TEST_AUTHORIZED_OVERDRAFTED','TEST','DEBIT_OVERDRAFT',5.0000,5.0000,'DefaultIdWhatever'),('TEST_29','TEST_AUTHORIZED_OVERDRAFTED','TEST2','CREDIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST10','TEST2','TEST2','CREDIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST11','TEST_AUTHORIZED_ASSET_EXPENSE','TEST','CREDIT',1.0000,1.0000,'Default3'),('TEST12','TEST_AUTHORIZED_ASSET_EXPENSE','TEST','CREDIT',1.0000,1.0000,'Default3'),('TEST13','TEST_AUTHORIZED_ASSET_EXPENSE','TEST2','DEBIT',2.0000,2.0000,'Default3'),('TEST14','TEST_AUTHORIZED_NO_ASSET_EXPENSE','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST15','TEST_AUTHORIZED_NO_ASSET_EXPENSE','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST16','TEST_AUTHORIZED_NO_ASSET_EXPENSE','TEST2','CREDIT',2.0000,2.0000,'DefaultIdWhatever'),('TEST17','TEST_SETTLED','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST18','TEST_SETTLED','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST19','TEST_SETTLED','TEST2','CREDIT',2.0000,2.0000,'DefaultIdWhatever'),('TEST2','TEST_NO_ASSET_EXPENSE','TEST2','CREDIT',2.0000,2.0000,'DefaultIdWhatever'),('TEST20','TEST_SETTLED','INTERNAL','CLEARING_CREDIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST21','TEST_SETTLED','INTERNAL2','CLEARING_DEBIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST22','TEST_SETTLED_WITH_FX_RATE_ID','TEST','DEBIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST23','TEST_SETTLED_WITH_FX_RATE_ID','TEST2','CREDIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST24','TEST_SETTLED_WITH_FX_RATE_ID','INTERNAL','CLEARING_DEBIT',50.0000,50.0000,'DefaultIdWhatever'),('TEST25','TEST_SETTLED_WITH_FX_RATE_ID','INTERNAL2','CLEARING_CREDIT',50.0000,50.0000,'DefaultIdWhatever'),('TEST26','TEST_OVERDRAFTED','TEST','DEBIT_OVERDRAFT',5.0000,5.0000,'DefaultIdWhatever'),('TEST27','TEST_OVERDRAFTED','TEST2','CREDIT',5.0000,5.0000,'DefaultIdWhatever'),('TEST3','TEST_ASSET_EXPENSE','TEST','CREDIT',1.0000,1.0000,'Default3'),('TEST4','TEST_ASSET_EXPENSE','TEST2','DEBIT',2.0000,2.0000,'Default4'),('TEST5','TEST_NO_ASSET_EXPENSE','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST6','TEST_ASSET_EXPENSE','TEST','CREDIT',1.0000,1.0000,'Default3'),('TEST7','TEST','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST8','TEST','TEST2','CREDIT',1.0000,1.0000,'DefaultIdWhatever'),('TEST9','TEST2','TEST','DEBIT',1.0000,1.0000,'DefaultIdWhatever');

UNLOCK TABLES;
