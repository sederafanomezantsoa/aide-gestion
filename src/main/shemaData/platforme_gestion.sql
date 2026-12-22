-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: gestion
-- ------------------------------------------------------
-- Server version	8.4.13-0ubuntu0.26.04.1

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `commande`
--

DROP TABLE IF EXISTS `commande`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `commande` (
  `id_commande` int NOT NULL AUTO_INCREMENT,
  `lieu` varchar(50) DEFAULT NULL,
  `date` datetime DEFAULT NULL,
  `statut` enum('attente','Ok','annulé') DEFAULT 'attente',
  `total_avec_frais` int NOT NULL,
  `id_user` int NOT NULL,
  PRIMARY KEY (`id_commande`),
  KEY `relationUserCommande` (`id_user`),
  CONSTRAINT `relationUserCommande` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`)
) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `commande`
--

LOCK TABLES `commande` WRITE;
/*!40000 ALTER TABLE `commande` DISABLE KEYS */;
INSERT INTO `commande` VALUES (2,'TAMAGA','2024-01-11 14:15:00','Ok',48000,2),(3,'FES  ','2024-01-12 09:00:00','Ok',22000,3),(4,'PARIS','2024-01-15 16:45:00','Ok',23500,4),(5,'LYON ','2024-01-16 11:20:00','annulé',44000,5),(6,'TANG ','2024-01-18 13:10:00','Ok',27000,6),(7,'AGAD ','2024-01-20 17:30:00','Ok',64500,7),(8,'CASA ','2024-01-22 10:00:00','Ok',25000,8),(9,'RABAT','2024-01-25 15:00:00','annulé',40000,9),(10,'FES  ','2024-01-28 12:00:00','Ok',26000,10),(11,'PARIS','2024-02-01 09:30:00','Ok',23500,11),(12,'LYON ','2024-02-03 14:00:00','annulé',22000,12),(13,'TANG ','2024-02-05 11:15:00','Ok',49000,13),(14,'AGAD ','2024-02-08 16:20:00','Ok',23000,14),(15,'CASA ','2024-02-10 10:45:00','attente',22000,15),(19,'LYON ','2024-02-20 14:45:00','annulé',22000,4),(20,'TANG ','2024-02-22 11:30:00','Ok',43000,5),(23,'RABAT','2024-03-01 13:00:00','Ok',43500,8),(24,'FES  ','2024-03-05 15:30:00','Ok',49000,9),(25,'PARIS','2024-03-08 09:45:00','Ok',70500,10),(26,'LYON ','2024-03-10 14:20:00','annulé',20000,11),(27,'TANG ','2024-03-12 11:00:00','Ok',25000,12),(28,'AGAD ','2024-03-15 16:30:00','Ok',26000,13),(29,'CASA ','2024-03-18 10:00:00','attente',40000,14),(30,'RABAT','2024-03-20 13:15:00','Ok',25500,15),(73,'itaosy','2026-12-18 13:20:00','attente',32000,6),(74,'itaosy','2026-12-18 13:25:00','attente',56000,28),(75,'itaosy','2026-12-21 10:55:00','attente',50000,11);
/*!40000 ALTER TABLE `commande` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `details_commande`
--

DROP TABLE IF EXISTS `details_commande`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `details_commande` (
  `id_detail` int NOT NULL AUTO_INCREMENT,
  `couleur` varchar(20) DEFAULT NULL,
  `taille` varchar(20) DEFAULT NULL,
  `nombre` int NOT NULL,
  `marque` varchar(20) DEFAULT NULL,
  `id_commande` int NOT NULL,
  `prix_unitaire` int DEFAULT NULL,
  PRIMARY KEY (`id_detail`),
  KEY `fk_details_commande` (`id_commande`),
  CONSTRAINT `fk_details_commande` FOREIGN KEY (`id_commande`) REFERENCES `commande` (`id_commande`)
) ENGINE=InnoDB AUTO_INCREMENT=57 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `details_commande`
--

LOCK TABLES `details_commande` WRITE;
/*!40000 ALTER TABLE `details_commande` DISABLE KEYS */;
INSERT INTO `details_commande` VALUES (2,'blanc','L',2,'adidas',2,NULL),(4,'bleu','M',1,'puma',3,NULL),(5,'noir','L',2,'converse',3,NULL),(7,'vert','M',3,'nike',7,NULL),(8,'noir','L',1,'puma',8,NULL),(9,'rouge','M',2,'converse',3,NULL),(10,'bleu','XL',1,'adidas',10,0),(11,'blanc','M',1,'nike',11,NULL),(12,'noir','L',1,'puma',12,NULL),(13,'rouge','XL',2,'converse',13,NULL),(14,'vert','M',1,'adidas',14,NULL),(15,'bleu','L',1,'nike',15,NULL),(17,'noir','M',1,'converse',12,NULL),(18,'rouge','L',1,'adidas',12,NULL),(19,'vert','XL',1,'nike',12,NULL),(20,'bleu','M',2,'puma',20,NULL),(21,'rouge','L',1,'converse',6,0),(22,'blanc','XL',1,'nike',6,0),(23,'rouge','M',2,'nike',10,NULL),(24,'vert','L',2,'puma',24,NULL),(25,'blanc','XL',3,'converse',25,0),(26,'blanc','M',1,'adidas',26,NULL),(27,'noir','L',1,'nike',27,NULL),(28,'rouge','XL',1,'puma',28,NULL),(29,'noir','M',2,'converse',29,0),(30,'bleu','L',1,'adidas',30,NULL),(55,'noir','M',1,'nike',74,2000),(56,'noir','L',2,'adidas',75,2000);
/*!40000 ALTER TABLE `details_commande` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `livraison`
--

DROP TABLE IF EXISTS `livraison`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `livraison` (
  `id_livraison` int NOT NULL AUTO_INCREMENT,
  `frais` int NOT NULL DEFAULT '0',
  `id_commande` int NOT NULL,
  `date_livraison` datetime DEFAULT NULL,
  PRIMARY KEY (`id_livraison`),
  KEY `relationLivraisonCommande` (`id_commande`),
  CONSTRAINT `relationLivraisonCommande` FOREIGN KEY (`id_commande`) REFERENCES `commande` (`id_commande`)
) ENGINE=InnoDB AUTO_INCREMENT=54 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `livraison`
--

LOCK TABLES `livraison` WRITE;
/*!40000 ALTER TABLE `livraison` DISABLE KEYS */;
INSERT INTO `livraison` VALUES (16,3000,15,'2024-02-13 10:45:00'),(17,3000,29,'2024-03-21 10:00:00'),(20,3000,3,'2024-02-18 00:00:00'),(21,3000,4,'2024-02-02 16:45:00'),(22,3000,6,'2024-02-03 10:10:00'),(23,3000,7,'2024-01-05 17:30:00'),(24,3000,8,'2023-11-25 10:00:00'),(25,3000,10,'2024-01-31 12:00:00'),(26,3000,11,'2024-02-04 09:30:00'),(27,3000,12,'2024-02-06 14:00:00'),(28,3000,13,'2024-02-08 11:15:00'),(29,3000,14,'2024-02-11 16:20:00'),(30,3000,19,'2024-02-23 14:45:00'),(31,3000,20,'2024-02-25 11:30:00'),(32,3000,23,'2024-03-04 13:00:00'),(33,3000,24,'2024-03-08 15:30:00'),(34,3000,25,'2024-03-11 09:45:00'),(35,3000,26,'2024-03-13 14:20:00'),(36,3000,27,'2024-03-15 11:00:00'),(37,3000,28,'2024-03-18 16:30:00'),(38,3000,30,'2024-03-23 13:15:00'),(51,3000,73,'2026-12-12 13:43:00'),(52,4000,74,'2026-12-18 16:30:00'),(53,4000,75,'2026-12-22 11:00:00');
/*!40000 ALTER TABLE `livraison` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `marque`
--

DROP TABLE IF EXISTS `marque`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `marque` (
  `id_marque` int NOT NULL AUTO_INCREMENT,
  `marque` varchar(10) DEFAULT NULL,
  PRIMARY KEY (`id_marque`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `marque`
--

LOCK TABLES `marque` WRITE;
/*!40000 ALTER TABLE `marque` DISABLE KEYS */;
INSERT INTO `marque` VALUES (1,'adidas'),(2,'nike'),(3,'puma'),(4,'converse');
/*!40000 ALTER TABLE `marque` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock`
--

DROP TABLE IF EXISTS `stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock` (
  `id_stock` int NOT NULL AUTO_INCREMENT,
  `couleur` varchar(10) DEFAULT NULL,
  `taille` enum('M','L','XL') DEFAULT NULL,
  `nombre` int DEFAULT NULL,
  `prix_unitaire` int NOT NULL,
  PRIMARY KEY (`id_stock`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock`
--

LOCK TABLES `stock` WRITE;
/*!40000 ALTER TABLE `stock` DISABLE KEYS */;
INSERT INTO `stock` VALUES (1,'noir','M',48,20000),(2,'noir','L',20,20000),(3,'noir','XL',20,23000),(4,'blanc','M',40,20000),(5,'blanc','L',25,20000),(6,'blanc','XL',8,23000),(7,'rouge','M',10,20000),(8,'rouge','L',10,20000),(9,'rouge','XL',5,23000),(10,'bleu','M',35,20000),(11,'bleu','L',20,20000),(12,'bleu','XL',10,23000),(13,'vert','M',15,20000),(14,'vert','L',7,20000),(15,'vert','XL',5,23000);
/*!40000 ALTER TABLE `stock` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id_user` int NOT NULL AUTO_INCREMENT,
  `nom` varchar(50) DEFAULT NULL,
  `email` varchar(50) DEFAULT NULL,
  `mdp` varchar(50) DEFAULT NULL,
  `role` enum('client','admin','assistant') DEFAULT 'client',
  `contact` varchar(20) DEFAULT NULL,
  `status` enum('active','inactive') DEFAULT 'inactive',
  PRIMARY KEY (`id_user`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (2,'Benali','s.benali@mail.com','pass123','client','0340848147','active'),(3,'El Fassi','o.elfassi@mail.com','pass123','client','0377196412','active'),(4,'Dubois','m.dubois@mail.com','pass123','client','0379098518','inactive'),(5,'Martin','p.martin@mail.com','pass123','client','0378104140','inactive'),(6,'Tazi','l.tazi@mail.com','pass123','client','0342091999','inactive'),(7,'Alaoui','k.alaoui@mail.com','pass123','client','0386810723','inactive'),(8,'Chraibi','n.chraibi@mail.com','pass123','client','0370575762','inactive'),(9,'Moreau','s.moreau@mail.com','pass123','client','0349642968','inactive'),(10,'Bennani','h.bennani@mail.com','pass123','client','0388034546','active'),(11,'Idrissi','s.idrissi@mail.com','pass123','client','0335869676','inactive'),(12,'Garcia','c.garcia@mail.com','pass123','client','0389212937','inactive'),(13,'Berrada','y.berrada@mail.com','pass123','client','0332218718','inactive'),(14,'Lahlou','a.lahlou@mail.com','pass123','client','0349239214','inactive'),(15,'Dupont','j.dupont@mail.com','pass123','client','0375576612','inactive'),(26,'Randria','sedera2001@gmail.com','00000','admin','0342182764','active'),(27,'sederakely','dd@gmail.com','00000','assistant','0342182764','active'),(28,'sedera','j@dfg','00000','client','0342182764','active');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vue_commandes`
--

DROP TABLE IF EXISTS `vue_commandes`;
/*!50001 DROP VIEW IF EXISTS `vue_commandes`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vue_commandes` AS SELECT 
 1 AS `id_commande`,
 1 AS `date`,
 1 AS `lieu`,
 1 AS `statut`,
 1 AS `id_user`,
 1 AS `nom_user`,
 1 AS `email_user`,
 1 AS `contact_user`,
 1 AS `nombre_articles`,
 1 AS `quantite_totale`,
 1 AS `sous_total`,
 1 AS `frais_livraison`,
 1 AS `montant_total`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `vue_commandes`
--

/*!50001 DROP VIEW IF EXISTS `vue_commandes`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`sedera`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vue_commandes` AS select `c`.`id_commande` AS `id_commande`,`c`.`date` AS `date`,`c`.`lieu` AS `lieu`,`c`.`statut` AS `statut`,`u`.`id_user` AS `id_user`,`u`.`nom` AS `nom_user`,`u`.`email` AS `email_user`,`u`.`contact` AS `contact_user`,coalesce(`d`.`nombre_articles`,0) AS `nombre_articles`,coalesce(`d`.`quantite_totale`,0) AS `quantite_totale`,coalesce(`d`.`sous_total`,0) AS `sous_total`,coalesce(`l`.`frais`,0) AS `frais_livraison`,`c`.`total_avec_frais` AS `montant_total` from (((`commande` `c` join `user` `u` on((`c`.`id_user` = `u`.`id_user`))) left join (select `details_commande`.`id_commande` AS `id_commande`,count(0) AS `nombre_articles`,sum(`details_commande`.`nombre`) AS `quantite_totale`,sum((`details_commande`.`nombre` * `details_commande`.`prix_unitaire`)) AS `sous_total` from `details_commande` group by `details_commande`.`id_commande`) `d` on((`c`.`id_commande` = `d`.`id_commande`))) left join (select `livraison`.`id_commande` AS `id_commande`,sum(`livraison`.`frais`) AS `frais` from `livraison` group by `livraison`.`id_commande`) `l` on((`c`.`id_commande` = `l`.`id_commande`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-22  5:54:03
