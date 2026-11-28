



CREATE TABLE IF NOT EXISTS `users` (
  `id` varchar(255) NOT NULL,
  `status` varchar(45) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id_UNIQUE` (`id`)
);


LOCK TABLES `users` WRITE;

INSERT IGNORE INTO `users` VALUES ('TEST','ACTIVE','2026-03-04 13:30:09',0);

UNLOCK TABLES;

