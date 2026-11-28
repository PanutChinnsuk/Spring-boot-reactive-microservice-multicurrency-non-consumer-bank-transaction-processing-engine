



CREATE TABLE IF NOT EXISTS `transaction_profiles` (
  `id` varchar(255) NOT NULL,
  `fx_direction` varchar(45) NOT NULL,
  `fx_rate_id` varchar(255) DEFAULT NULL,
  `posted_at` timestamp NULL DEFAULT NULL,
  `reversed_of_transaction_id` varchar(255) DEFAULT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `transaction_id_UNIQUE` (`id`),
  UNIQUE KEY `reversed_of_transaction_id_UNIQUE` (`reversed_of_transaction_id`),
  KEY `fk_transaction_profiles_fx_rate_id_idx` (`fx_rate_id`),
  KEY `fk_transaction_profiles_reversed_of_transaction_id_optional_idx` (`reversed_of_transaction_id`),
  CONSTRAINT `fk_transaction_profiles_fx_rate_id` FOREIGN KEY (`fx_rate_id`) REFERENCES `fx_rates` (`id`),
  CONSTRAINT `fk_transaction_profiles_reversed_of_transaction_id_optional` FOREIGN KEY (`reversed_of_transaction_id`) REFERENCES `transactions` (`id`),
  CONSTRAINT `fk_transaction_profiles_transaction_id` FOREIGN KEY (`id`) REFERENCES `transactions` (`id`)
);



LOCK TABLES `transaction_profiles` WRITE;

INSERT IGNORE INTO `transaction_profiles` VALUES ('TEST','NONE',NULL,NULL,NULL,0),('TEST_ASSET_EXPENSE','NONE',NULL,NULL,NULL,0),('TEST_AUTHORIZED_ASSET_EXPENSE','NONE',NULL,NULL,NULL,0),('TEST_AUTHORIZED_NO_ASSET_EXPENSE','NONE',NULL,NULL,NULL,0),('TEST_AUTHORIZED_OVERDRAFTED','NONE',NULL,NULL,NULL,0),('TEST_CANCEL_HAS_EVERYTHING','NONE',NULL,NULL,NULL,0),('TEST_CANCEL_NO_PROCESSED_EVENT','NONE',NULL,NULL,NULL,0),('TEST_CANCEL_PROCESSED_EVENT','NONE',NULL,NULL,NULL,0),('TEST_CANCEL_PROCESSED_WITH_OVERDRAFT_CONTENT','NONE',NULL,NULL,NULL,0),('TEST_EMPTY_PENDING_POSTED','NONE',NULL,NULL,NULL,0),('TEST_NO_ASSET_EXPENSE','NONE',NULL,NULL,NULL,0),('TEST_OVERDRAFTED','NONE',NULL,NULL,NULL,0),('TEST_REVERSED_OF_TEST_EMPTY','NONE',NULL,NULL,'TEST_EMPTY',0),('TEST_SETTLED','BID',NULL,NULL,NULL,0),('TEST_SETTLED_WITH_FX_RATE_ID','NONE','TEST',NULL,NULL,0),('TEST2','NONE',NULL,NULL,NULL,0);

UNLOCK TABLES;
