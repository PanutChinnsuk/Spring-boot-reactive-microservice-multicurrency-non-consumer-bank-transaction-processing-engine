



CREATE TABLE IF NOT EXISTS `user_credential_profiles` (
  `id` varchar(255) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `pin_hash` varchar(255) DEFAULT NULL,
  `recovery_password_hash` varchar(255) DEFAULT NULL,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`),
  CONSTRAINT `fk_user_credential_profiles_user_id` FOREIGN KEY (`id`) REFERENCES `users` (`id`)
);

