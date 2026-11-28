
CREATE TABLE IF NOT EXISTS `account_processed_balance_change_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `event_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`)
);
