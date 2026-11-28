



CREATE TABLE IF NOT EXISTS `user_role_list` (
  `id` varchar(255) NOT NULL,
  `role_enum` varchar(45) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `role_UNIQUE` (`role_enum`)
);



LOCK TABLES `user_role_list` WRITE;

INSERT IGNORE INTO `user_role_list` VALUES ('bab1d343-acce-4065-ad9d-492742bd285c','ADMINISTRATOR'),('d5822698-2288-4c78-aba3-6d2ccbd0abbc','REGISTRATOR'),('86e008b7-0873-4ad2-9a28-7f9cafd38680','USER');

UNLOCK TABLES;
