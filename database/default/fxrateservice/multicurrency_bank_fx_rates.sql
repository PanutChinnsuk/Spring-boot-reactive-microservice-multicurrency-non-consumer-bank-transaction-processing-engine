


CREATE TABLE IF NOT EXISTS `fx_rates` (
  `id` varchar(255) NOT NULL,
  `base_currency` varchar(45) NOT NULL,
  `quote_currency` varchar(45) NOT NULL,
  `bid_rate` decimal(19,8) NOT NULL,
  `ask_rate` decimal(19,8) NOT NULL,
  `mid_rate` decimal(19,8) NOT NULL,
  `treasury_rate` decimal(19,8) NOT NULL,
  `timestamp` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `timestamp_UNIQUE` (`timestamp`)
);

LOCK TABLES `fx_rates` WRITE;

INSERT IGNORE INTO `fx_rates` VALUES ('TEST','USD','THB',25.00000000,50.00000000,37.50000000,40.00000000,'2026-03-04 13:30:09'),('TEST2','USD','CAD',15.00000000,25.00000000,22.00000000,32.00000000,'2026-03-04 13:31:09'),('TEST3','USD','AED',150.00000000,225.00000000,165.00000000,185.00000000,'2026-03-04 13:32:09');

UNLOCK TABLES;
