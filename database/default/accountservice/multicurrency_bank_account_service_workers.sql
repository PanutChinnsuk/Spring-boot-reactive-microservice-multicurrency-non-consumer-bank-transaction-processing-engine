
CREATE TABLE IF NOT EXISTS `account_service_workers` (
  `id` varchar(255) NOT NULL,
  `worker_name` varchar(100) NOT NULL,
  `last_worked` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `version` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `id_UNIQUE` (`id`),
  UNIQUE KEY `worker_name_UNIQUE` (`worker_name`)
);

LOCK TABLES `account_service_workers` WRITE;

INSERT IGNORE INTO `account_service_workers` VALUES ('Default','TRANSACTION','2026-11-19 05:12:57',39);

UNLOCK TABLES;

