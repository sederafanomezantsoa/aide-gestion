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
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `commande`
--

LOCK TABLES `commande` WRITE;
/*!40000 ALTER TABLE `commande` DISABLE KEYS */;
INSERT INTO `commande` VALUES (1,'CASA ','2024-01-10 10:30:00','Ok',23000,1),(2,'RABAT','2024-01-11 14:15:00','Ok',48000,2),(3,'FES  ','2024-01-12 09:00:00','annulé',22000,3),(4,'PARIS','2024-01-15 16:45:00','Ok',23500,4),(5,'LYON ','2024-01-16 11:20:00','attente',44000,5),(6,'TANG ','2024-01-18 13:10:00','Ok',27000,6),(7,'AGAD ','2024-01-20 17:30:00','Ok',64500,7),(8,'CASA ','2024-01-22 10:00:00','Ok',25000,8),(9,'RABAT','2024-01-25 15:00:00','attente',40000,9),(10,'FES  ','2024-01-28 12:00:00','Ok',26000,10),(11,'PARIS','2024-02-01 09:30:00','Ok',23500,11),(12,'LYON ','2024-02-03 14:00:00','annulé',22000,12),(13,'TANG ','2024-02-05 11:15:00','Ok',49000,13),(14,'AGAD ','2024-02-08 16:20:00','Ok',23000,14),(15,'CASA ','2024-02-10 10:45:00','attente',22000,15),(16,'RABAT','2024-02-12 13:30:00','Ok',92000,1),(17,'FES  ','2024-02-15 15:10:00','Ok',23500,2),(18,'PARIS','2024-02-18 09:00:00','Ok',26500,3),(19,'LYON ','2024-02-20 14:45:00','annulé',22000,4),(20,'TANG ','2024-02-22 11:30:00','Ok',43000,5),(21,'AGAD ','2024-02-25 16:00:00','Ok',26000,6),(22,'CASA ','2024-02-28 10:15:00','attente',22000,7),(23,'RABAT','2024-03-01 13:00:00','Ok',43500,8),(24,'FES  ','2024-03-05 15:30:00','Ok',49000,9),(25,'PARIS','2024-03-08 09:45:00','Ok',70500,10),(26,'LYON ','2024-03-10 14:20:00','annulé',20000,11),(27,'TANG ','2024-03-12 11:00:00','Ok',25000,12),(28,'AGAD ','2024-03-15 16:30:00','Ok',26000,13),(29,'CASA ','2024-03-18 10:00:00','attente',40000,14),(30,'RABAT','2024-03-20 13:15:00','Ok',25500,15),(44,'itaosy','2026-12-08 10:25:43','attente',10000,1),(47,'itaosy','2026-12-08 11:38:44','attente',10000,1),(54,'itaosy','2026-12-08 11:59:45','attente',10000,1),(55,'itaosy','2026-12-08 12:05:42','attente',10000,1),(56,'itaosy','2026-12-08 12:13:13','attente',10000,1),(57,'itaosy','2026-12-08 12:24:37','attente',10000,1),(58,'itaosy','2026-12-08 12:25:41','attente',10000,1),(59,'itaosy','2026-12-08 12:28:35','attente',10000,1);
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
  `id_stock` int DEFAULT NULL,
  `prix_unitaire` int DEFAULT NULL,
  PRIMARY KEY (`id_detail`),
  KEY `fk_details_stock` (`id_stock`),
  KEY `fk_details_commande` (`id_commande`),
  CONSTRAINT `fk_details_commande` FOREIGN KEY (`id_commande`) REFERENCES `commande` (`id_commande`),
  CONSTRAINT `fk_details_stock` FOREIGN KEY (`id_stock`) REFERENCES `stock` (`id_stock`)
) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `details_commande`
--

LOCK TABLES `details_commande` WRITE;
/*!40000 ALTER TABLE `details_commande` DISABLE KEYS */;
INSERT INTO `details_commande` VALUES (1,'BLK','M',1,'NK',1,NULL,NULL),(2,'WHT','L',2,'AD',2,NULL,NULL),(3,'RED','XL',1,'NK',1,NULL,NULL),(4,'BLU','M',1,'PM',3,NULL,NULL),(5,'BLK','L',2,'CS',3,NULL,NULL),(6,'WHT','XL',1,'AD',1,NULL,NULL),(7,'GRN','M',3,'NK',7,NULL,NULL),(8,'BLK','L',1,'PM',8,NULL,NULL),(9,'RED','M',2,'CS',3,NULL,NULL),(10,'BLU','XL',1,'AD',10,NULL,NULL),(11,'WHT','M',1,'NK',11,NULL,NULL),(12,'BLK','L',1,'PM',12,NULL,NULL),(13,'RED','XL',2,'CS',13,NULL,NULL),(14,'GRN','M',1,'AD',14,NULL,NULL),(15,'BLU','L',1,'NK',15,NULL,NULL),(16,'WHT','XL',4,'PM',16,NULL,NULL),(17,'BLK','M',1,'CS',12,NULL,NULL),(18,'RED','L',1,'AD',12,NULL,NULL),(19,'GRN','XL',1,'NK',12,NULL,NULL),(20,'BLU','M',2,'PM',20,NULL,NULL),(21,'WHT','L',1,'CS',6,NULL,NULL),(22,'BLK','XL',1,'AD',6,NULL,NULL),(23,'RED','M',2,'NK',10,NULL,NULL),(24,'GRN','L',2,'PM',24,NULL,NULL),(25,'BLU','XL',3,'CS',25,NULL,NULL),(26,'WHT','M',1,'AD',26,NULL,NULL),(27,'BLK','L',1,'NK',27,NULL,NULL),(28,'RED','XL',1,'PM',28,NULL,NULL),(29,'GRN','M',2,'CS',29,NULL,NULL),(30,'BLU','L',1,'AD',30,NULL,NULL),(39,'blanc','L',2,'boss',44,1,2000),(40,'black','XL',1,'nike',44,1,2000),(41,'BLK','L',2,'boss',54,1,2000),(42,'WHT','XL',1,'nike',54,1,2000),(43,'BLK','L',2,'boss',55,1,2000),(44,'WHT','XL',1,'nike',55,1,2000),(45,'BLK','L',2,'boss',56,1,2000),(46,'WHT','XL',1,'nike',56,1,2000),(47,'BLK','L',2,'boss',57,1,2000),(48,'WHT','XL',1,'nike',57,1,2000),(49,'BLK','L',2,'boss',58,1,2000),(50,'WHT','XL',1,'nike',58,1,2000),(51,'BLK','L',2,'boss',59,1,2000),(52,'WHT','XL',1,'nike',59,1,2000);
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
  PRIMARY KEY (`id_livraison`),
  KEY `relationLivraisonCommande` (`id_commande`),
  CONSTRAINT `relationLivraisonCommande` FOREIGN KEY (`id_commande`) REFERENCES `commande` (`id_commande`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `livraison`
--

LOCK TABLES `livraison` WRITE;
/*!40000 ALTER TABLE `livraison` DISABLE KEYS */;
/*!40000 ALTER TABLE `livraison` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock`
--

DROP TABLE IF EXISTS `stock`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock` (
  `id_stock` int NOT NULL AUTO_INCREMENT,
  `couleur` varchar(3) DEFAULT NULL,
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
INSERT INTO `stock` VALUES (1,'BLK','M',50,20000),(2,'BLK','L',24,20000),(3,'BLK','XL',20,23000),(4,'WHT','M',40,20000),(5,'WHT','L',25,20000),(6,'WHT','XL',9,23000),(7,'RED','M',10,20000),(8,'RED','L',10,20000),(9,'RED','XL',5,23000),(10,'BLU','M',35,20000),(11,'BLU','L',20,20000),(12,'BLU','XL',10,23000),(13,'GRN','M',15,20000),(14,'GRN','L',15,20000),(15,'GRN','XL',5,23000);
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
  PRIMARY KEY (`id_user`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'Amrani','y.amrani@mail.com','pass123','client','11111'),(2,'Benali','s.benali@mail.com','pass123','client','22222'),(3,'El Fassi','o.elfassi@mail.com','pass123','client','33333'),(4,'Dubois','m.dubois@mail.com','pass123','client','44444'),(5,'Martin','p.martin@mail.com','pass123','client','55555'),(6,'Tazi','l.tazi@mail.com','pass123','client','66666'),(7,'Alaoui','k.alaoui@mail.com','pass123','client','77777'),(8,'Chraibi','n.chraibi@mail.com','pass123','client','88888'),(9,'Moreau','s.moreau@mail.com','pass123','client','99999'),(10,'Bennani','h.bennani@mail.com','pass123','client','10101'),(11,'Idrissi','s.idrissi@mail.com','pass123','client','20202'),(12,'Garcia','c.garcia@mail.com','pass123','client','30303'),(13,'Berrada','y.berrada@mail.com','pass123','client','40404'),(14,'Lahlou','a.lahlou@mail.com','pass123','client','50505'),(15,'Dupont','j.dupont@mail.com','pass123','client','60606'),(16,'Admin','admin@mail.com','admin123','admin','00000'),(17,'Assist','assist@mail.com','assist123','assistant','00001');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vue_commandes_resume`
--

DROP TABLE IF EXISTS `vue_commandes_resume`;
/*!50001 DROP VIEW IF EXISTS `vue_commandes_resume`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vue_commandes_resume` AS SELECT 
 1 AS `id_commande`,
 1 AS `lieu`,
 1 AS `date_commande`,
 1 AS `statut`,
 1 AS `total_avec_frais`,
 1 AS `id_user`,
 1 AS `nom_client`,
 1 AS `email_client`,
 1 AS `contact_client`,
 1 AS `nombre_lignes`,
 1 AS `quantite_totale`,
 1 AS `frais_livraison`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `vue_commandes_resume`
--

/*!50001 DROP VIEW IF EXISTS `vue_commandes_resume`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`sedera`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vue_commandes_resume` AS select `c`.`id_commande` AS `id_commande`,`c`.`lieu` AS `lieu`,`c`.`date` AS `date_commande`,`c`.`statut` AS `statut`,`c`.`total_avec_frais` AS `total_avec_frais`,`u`.`id_user` AS `id_user`,`u`.`nom` AS `nom_client`,`u`.`email` AS `email_client`,`u`.`contact` AS `contact_client`,coalesce(`d`.`nombre_articles`,0) AS `nombre_lignes`,coalesce(`d`.`quantite_totale`,0) AS `quantite_totale`,coalesce(`l`.`total_frais_livraison`,0) AS `frais_livraison` from (((`commande` `c` join `user` `u` on((`u`.`id_user` = `c`.`id_user`))) left join (select `details_commande`.`id_commande` AS `id_commande`,count(0) AS `nombre_articles`,sum(`details_commande`.`nombre`) AS `quantite_totale` from `details_commande` group by `details_commande`.`id_commande`) `d` on((`d`.`id_commande` = `c`.`id_commande`))) left join (select `livraison`.`id_commande` AS `id_commande`,sum(`livraison`.`frais`) AS `total_frais_livraison` from `livraison` group by `livraison`.`id_commande`) `l` on((`l`.`id_commande` = `c`.`id_commande`))) */;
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

-- Dump completed on 2026-12-09 14:02:33
