
CREATE TABLE IF NOT EXISTS `customer_type_list` (
  `id` varchar(255) NOT NULL,
  `type_enum` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `type_enum_UNIQUE` (`type_enum`)
);

LOCK TABLES `customer_type_list` WRITE;

INSERT IGNORE INTO `customer_type_list` VALUES ('1c95b5e5-ed25-48ec-92d3-4b3da21451d8','REGULAR');

UNLOCK TABLES;


