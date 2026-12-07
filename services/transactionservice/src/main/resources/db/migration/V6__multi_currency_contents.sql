SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `transaction_multi_currency_contents` (
  `id` varchar(255) NOT NULL,
  `transaction_id` varchar(255) NOT NULL,
  `from_transaction_line_id` varchar(255) NOT NULL,
  `to_transaction_line_id` varchar(255) NOT NULL,
  `from_currency` varchar(45) NOT NULL,
  `to_currency` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
   KEY `fk_transaction_multicurrency_contents_transaction_idx` (`transaction_id`),
  KEY `fk_transaction_multicurrency_contents_from_transaction_line_idx` (`from_transaction_line_id`),
  KEY `fk_transaction_multicurrency_contents_to_transaction_line_idx` (`to_transaction_line_id`),
  CONSTRAINT `fk_transaction_multicurrency_contents_from_transaction_line_id` FOREIGN KEY (`from_transaction_line_id`) REFERENCES `transaction_lines` (`id`),
  CONSTRAINT `fk_transaction_multicurrency_contents_to_transaction_line_id` FOREIGN KEY (`to_transaction_line_id`) REFERENCES `transaction_lines` (`id`),
   CONSTRAINT `fk_transaction_multicurrency_contents_transaction_id` FOREIGN KEY (`transaction_id`) REFERENCES `transactions` (`id`)

);

SET FOREIGN_KEY_CHECKS = 1;