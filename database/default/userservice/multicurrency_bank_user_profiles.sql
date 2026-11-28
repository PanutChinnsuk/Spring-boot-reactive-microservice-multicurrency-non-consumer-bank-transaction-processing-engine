



CREATE TABLE IF NOT EXISTS `user_profiles` (
  `id` varchar(255) NOT NULL,
  `username` varchar(255) NOT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`),
  UNIQUE KEY `username_UNIQUE` (`username`),
  CONSTRAINT `fk_user_profiles_user_id` FOREIGN KEY (`id`) REFERENCES `users` (`id`)
);

LOCK TABLES `user_profiles` WRITE;

INSERT IGNORE INTO `user_profiles` VALUES ('TEST','TEST',0);

UNLOCK TABLES;
