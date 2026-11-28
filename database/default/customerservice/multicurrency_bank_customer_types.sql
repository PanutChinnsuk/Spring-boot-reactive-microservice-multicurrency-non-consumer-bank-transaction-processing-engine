

CREATE TABLE IF NOT EXISTS `customer_types` (
  `id` varchar(255) NOT NULL,
  `customer_id` varchar(255) NOT NULL,
  `customer_type_list_element_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_customer_types_customer_id_idx` (`customer_id`),
  KEY `fk_customer_types_customer_type_enum_id_idx` (`customer_type_list_element_id`),
  CONSTRAINT `fk_customer_types_customer_id` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`),
  CONSTRAINT `fk_customer_types_customer_type_list_element_id` FOREIGN KEY (`customer_type_list_element_id`) REFERENCES `customer_type_list` (`id`)
);

