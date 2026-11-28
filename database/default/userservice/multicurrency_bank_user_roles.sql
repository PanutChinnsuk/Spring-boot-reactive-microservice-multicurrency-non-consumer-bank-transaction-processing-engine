


CREATE TABLE IF NOT EXISTS `user_roles` (
  `id` varchar(255) NOT NULL,
  `user_id` varchar(255) NOT NULL,
  `user_role_list_element_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_role_id_UNIQUE` (`id`),
  KEY `fk_user_roles_user_id_idx` (`user_id`),
  KEY `fk_user_roles_user_role_enum_id_idx` (`user_role_list_element_id`),
  CONSTRAINT `fk_user_roles_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_user_roles_user_role_list_element_id` FOREIGN KEY (`user_role_list_element_id`) REFERENCES `user_role_list` (`id`)
);



