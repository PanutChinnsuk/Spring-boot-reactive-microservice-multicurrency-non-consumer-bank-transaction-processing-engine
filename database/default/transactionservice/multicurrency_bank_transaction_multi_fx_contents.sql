


CREATE TABLE IF NOT EXISTS `transaction_multi_fx_contents` (
  `id` varchar(255) NOT NULL,
  `transaction_id` varchar(255) NOT NULL,
  `fx_rate_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_transaction_multi_fx_contents_transaction_id_idx` (`transaction_id`),
  KEY `fk_transaction_multi_fx_contents_fx_rate_id_idx` (`fx_rate_id`),
  CONSTRAINT `fk_transaction_multi_fx_contents_fx_rate_id` FOREIGN KEY (`fx_rate_id`) REFERENCES `fx_rates` (`id`),
  CONSTRAINT `fk_transaction_multi_fx_contents_transaction_id` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)
);

LOCK TABLES `transaction_multi_fx_contents` WRITE;

INSERT IGNORE INTO `transaction_multi_fx_contents` VALUES ('223fbe9a-82bf-450d-868c-2f3e18e261e5','49cf36e8-216f-495b-b509-380e5879efe5','TEST'),('3901f5fd-8b6d-4a01-9a1c-8414340f2c39','efa5c018-b4aa-4f9c-9eeb-e1d0888b43fd','TEST'),('cb42755c-599c-472f-9675-176fa28882ec','72f8cbc3-6b88-45d8-b717-3759154e5121','TEST'),('e62caaa7-9aa6-4a87-8163-5cd2195276e4','3843c998-e01d-4b7b-9281-756738ee8b92','TEST');

UNLOCK TABLES;
