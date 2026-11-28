
CREATE TABLE IF NOT EXISTS IF NOT EXISTS `internal_accounts` (
  `id` varchar(255) NOT NULL,
  `account_id` varchar(255) NOT NULL,
  `internal_account_type` varchar(45) NOT NULL,
  `internal_account_branch_id` varchar(255) NOT NULL,
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_internal_accounts_internal_account_branch_id_idx` (`internal_account_branch_id`),
  KEY `fk_internal_accounts_account_id_idx` (`account_id`),
  CONSTRAINT `fk_internal_accounts_account_id` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `fk_internal_accounts_internal_account_branch_id` FOREIGN KEY (`internal_account_branch_id`) REFERENCES `internal_account_branches` (`id`)
);

LOCK TABLES `internal_accounts` WRITE;

INSERT IGNORE INTO `internal_accounts` VALUES ('TEST','INTERNAL','FX_PROFIT','TEST'),('TEST2','INTERNAL2','FX_CLEARING','TEST');

UNLOCK TABLES;

