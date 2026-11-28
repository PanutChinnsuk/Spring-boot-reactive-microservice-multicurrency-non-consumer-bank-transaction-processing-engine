
CREATE TABLE IF NOT EXISTS `account_profiles` (
  `id` varchar(255) NOT NULL,
  `account_currency` varchar(45) NOT NULL,
  `account_type` varchar(45) NOT NULL,
  `status` varchar(45) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `account_id_UNIQUE` (`id`),
  CONSTRAINT `fk_account_profiles_account_id` FOREIGN KEY (`id`) REFERENCES `accounts` (`id`)
);



LOCK TABLES `account_profiles` WRITE;

INSERT IGNORE INTO `account_profiles` VALUES ('04eb7e73-1fe5-4b52-b187-4d56b22a6653','USD','BANK','ACTIVE',0),('2f339271-ee20-404e-acf2-8432870fe6e3','USD','BANK','ACTIVE',0),('40a58f72-c647-4777-86f0-38047fa0fcff','USD','BANK','ACTIVE',0),('4e1a0edc-994d-4a53-b601-1e61347e0155','USD','BANK','ACTIVE',0),('741804a8-fda8-4f48-9ee3-e987d9074d7d','USD','BANK','ACTIVE',0),('7afdc087-3d40-4649-b7e2-4b365e4ab055','USD','BANK','ACTIVE',0),('d26ce1ca-b7a7-495c-a7e2-76cc73a83dc5','USD','BANK','ACTIVE',0),('INTERNAL','USD','BANK','ACTIVE',0),('INTERNAL2','USD','BANK','ACTIVE',0),('TEST','USD','BANK','ACTIVE',0),('TEST2','USD','BANK','ACTIVE',0);

UNLOCK TABLES;
