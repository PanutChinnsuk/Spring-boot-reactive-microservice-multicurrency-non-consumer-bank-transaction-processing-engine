


CREATE TABLE IF NOT EXISTS `customer_profiles` (
  `id` varchar(255) NOT NULL,
  `firstname` varchar(100) NOT NULL,
  `lastname` varchar(100) NOT NULL,
  `address` varchar(255) NOT NULL,
  `age` int NOT NULL,
  `gender` varchar(45) NOT NULL,
  `citizen_id` varchar(100) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_id_UNIQUE` (`id`),
  CONSTRAINT `fk_customer_profiles_customer_id` FOREIGN KEY (`id`) REFERENCES `customers` (`id`)
);


LOCK TABLES `customer_profiles` WRITE;

INSERT IGNORE INTO `customer_profiles` VALUES ('TEST','TEST','TEST','TEST',20,'MALE','TEST',0);

UNLOCK TABLES;
