
CREATE TABLE IF NOT EXISTS `internal_account_branches` (
  `id` varchar(255) NOT NULL,
  `branch` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idinternal_account_branches_UNIQUE` (`id`),
  UNIQUE KEY `branch_UNIQUE` (`branch`)
);

LOCK TABLES `internal_account_branches` WRITE;

INSERT IGNORE INTO `internal_account_branches` VALUES ('TEST','MAIN'),('TEST2','SECOND');

UNLOCK TABLES;
