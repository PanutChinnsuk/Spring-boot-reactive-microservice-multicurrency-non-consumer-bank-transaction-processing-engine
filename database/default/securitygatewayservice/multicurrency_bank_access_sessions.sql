


CREATE TABLE IF NOT EXISTS `security_access_sessions` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `revoked` tinyint(1) NOT NULL,
  `expires_at` timestamp NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  KEY `fk_security_access_sessions_user_id_idx` (`user_id`),
  CONSTRAINT `fk_security_access_sessions_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);

