-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: employeehub_db
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `attendance`
--

DROP TABLE IF EXISTS `attendance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `attendance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attendance_date` date NOT NULL,
  `check_in_time` time DEFAULT NULL,
  `check_out_time` time DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `status` enum('ABSENT','HALF_DAY','LATE','ON_LEAVE','PRESENT') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `working_hours` decimal(5,2) DEFAULT NULL,
  `employee_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_attendance_employee_date` (`employee_id`,`attendance_date`),
  CONSTRAINT `FKb48lmkou5j4rvde9sr88bqgjw` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `attendance`
--

LOCK TABLES `attendance` WRITE;
/*!40000 ALTER TABLE `attendance` DISABLE KEYS */;
INSERT INTO `attendance` VALUES (1,'2026-12-12',NULL,NULL,'2026-12-12 16:12:31.000000','Updated by Cypress automation.','ABSENT','2026-12-13 15:59:11.000000',0.00,2),(2,'2026-12-12','04:04:00','05:05:00','2026-12-12 16:13:14.000000','xfds','PRESENT','2026-12-12 16:13:14.000000',1.02,12),(3,'2026-12-12',NULL,NULL,'2026-12-12 16:13:36.000000',NULL,'ABSENT','2026-12-12 17:24:22.000000',0.00,14),(4,'2019-11-30','09:00:00','17:00:00','2026-12-13 15:58:40.000000','Cypress attendance test 1797157718668','PRESENT','2026-12-13 15:58:40.000000',8.00,2),(5,'2023-12-14','09:00:00','17:00:00','2026-12-13 15:58:48.000000','Cypress attendance test 1797157726739','PRESENT','2026-12-13 15:58:48.000000',8.00,2),(6,'2025-10-24',NULL,NULL,'2026-12-13 15:59:06.000000',NULL,'ABSENT','2026-12-13 15:59:06.000000',0.00,2),(7,'2020-07-30','09:00:00','17:00:00','2026-12-13 15:59:09.000000','Cypress attendance test 1797157747891','PRESENT','2026-12-13 15:59:09.000000',8.00,2),(8,'2020-07-29','09:00:00','17:00:00','2026-12-13 15:59:14.000000','Cypress attendance test 1797157752465','PRESENT','2026-12-13 15:59:14.000000',8.00,2),(9,'2025-01-26','09:00:00','17:00:00','2026-12-13 16:02:13.000000','Cypress attendance test 1797157930789','PRESENT','2026-12-13 16:02:13.000000',8.00,2),(10,'2023-09-22','09:00:00','17:00:00','2026-12-13 16:02:21.000000','Cypress attendance test 1797157939927','PRESENT','2026-12-13 16:02:21.000000',8.00,2),(11,'2026-07-26',NULL,NULL,'2026-12-13 16:02:24.000000',NULL,'ABSENT','2026-12-13 16:02:24.000000',0.00,2),(12,'2023-09-23','09:00:00','17:00:00','2026-12-13 16:02:27.000000','Cypress attendance test 1797157945865','PRESENT','2026-12-13 16:02:27.000000',8.00,2),(13,'2024-10-22','09:00:00','17:00:00','2026-12-13 16:02:33.000000','Cypress attendance test 1797157950953','PRESENT','2026-12-13 16:02:33.000000',8.00,2),(14,'2024-06-24','09:00:00','17:00:00','2026-12-22 23:32:00.000000','Cypress attendance test 1797962518820','PRESENT','2026-12-22 23:32:00.000000',8.00,2),(15,'2023-09-21','09:00:00','17:00:00','2026-12-22 23:32:09.000000','Cypress attendance test 1797962527505','PRESENT','2026-12-22 23:32:09.000000',8.00,2),(16,'2026-05-05',NULL,NULL,'2026-12-22 23:32:11.000000',NULL,'ABSENT','2026-12-22 23:32:11.000000',0.00,2),(17,'2026-05-21','09:00:00','17:00:00','2026-12-22 23:32:15.000000','Cypress attendance test 1797962533144','PRESENT','2026-12-22 23:32:15.000000',8.00,2),(18,'2020-03-17','09:00:00','17:00:00','2026-12-22 23:32:20.000000','Cypress attendance test 1797962538261','PRESENT','2026-12-22 23:32:20.000000',8.00,2),(19,'2024-08-06','09:00:00','17:00:00','2026-12-23 10:48:54.000000','Cypress attendance test 1798003132140','PRESENT','2026-12-23 10:48:54.000000',8.00,2),(20,'2025-04-30','09:00:00','17:00:00','2026-12-23 10:49:02.000000','Cypress attendance test 1798003140332','PRESENT','2026-12-23 10:49:02.000000',8.00,2),(21,'2021-09-19',NULL,NULL,'2026-12-23 10:49:04.000000',NULL,'ABSENT','2026-12-23 10:49:04.000000',0.00,2),(22,'2024-03-27','09:00:00','17:00:00','2026-12-23 10:49:07.000000','Cypress attendance test 1798003146020','PRESENT','2026-12-23 10:49:07.000000',8.00,2),(23,'2026-11-28','09:00:00','17:00:00','2026-12-23 10:49:14.000000','Cypress attendance test 1798003151066','PRESENT','2026-12-23 10:49:14.000000',8.00,2);
/*!40000 ALTER TABLE `attendance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `departments`
--

DROP TABLE IF EXISTS `departments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `departments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `code` varchar(20) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `manager_name` varchar(100) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKj6cwks7xecs5jov19ro8ge3qk` (`name`),
  UNIQUE KEY `UKl7tivi5261wxdnvo6cct9gg6t` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `departments`
--

LOCK TABLES `departments` WRITE;
/*!40000 ALTER TABLE `departments` DISABLE KEYS */;
INSERT INTO `departments` VALUES (1,'','DEPT','2026-12-12 15:40:05.000000',NULL,NULL,'IT','2026-12-12 15:40:05.000000'),(2,'','DCS','2026-12-12 15:40:05.000000',NULL,NULL,'DCS','2026-12-12 15:40:05.000000'),(3,'','DEPT1','2026-12-12 15:40:06.000000',NULL,NULL,'df','2026-12-12 15:40:06.000000'),(4,'','ASFD','2026-12-12 15:40:06.000000',NULL,NULL,'asfdf','2026-12-12 15:40:06.000000'),(5,'','ASFD1','2026-12-12 15:40:06.000000',NULL,NULL,'asfddasf','2026-12-12 15:40:06.000000'),(6,'','GFGG','2026-12-12 15:40:06.000000',NULL,NULL,'gfggfdg','2026-12-12 15:40:06.000000'),(7,'','DSD','2026-12-12 15:40:06.000000',NULL,NULL,'dsd','2026-12-12 15:40:06.000000'),(8,'','DFGD','2026-12-12 15:40:06.000000',NULL,NULL,'dfgds','2026-12-12 15:40:06.000000'),(9,'','CY24785','2026-12-13 15:24:05.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797155624785','2026-12-13 15:24:05.000000'),(10,'','CY73390','2026-12-13 15:24:45.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797155673390','2026-12-13 15:24:45.000000'),(11,'','CY47251610','2026-12-13 15:30:55.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156047251610','2026-12-13 15:30:55.000000'),(12,'','CY57300144','2026-12-13 15:31:00.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 1797156057300144','2026-12-13 15:31:02.000000'),(13,'\0','CY63370322','2026-12-13 15:31:06.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156063370322','2026-12-13 15:31:07.000000'),(15,'','CY66235878','2026-12-13 15:34:29.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156266235878','2026-12-13 15:34:29.000000'),(16,'','CY27114513','2026-12-13 15:34:34.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 179715627114513','2026-12-13 15:34:35.000000'),(17,'\0','CY77336536','2026-12-13 15:34:40.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156277336536','2026-12-13 15:34:41.000000'),(19,'','CY91877325','2026-12-13 15:34:57.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156291877325','2026-12-13 15:34:57.000000'),(20,'','CY03302126','2026-12-13 15:35:07.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156303302126','2026-12-13 15:35:07.000000'),(21,'','CY09651865','2026-12-13 15:35:16.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156309651865','2026-12-13 15:35:16.000000'),(22,'','CY22923190','2026-12-13 15:35:28.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156322923190','2026-12-13 15:35:28.000000'),(23,'','CY31889439','2026-12-13 15:35:37.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156331889439','2026-12-13 15:35:37.000000'),(24,'','CY44777489','2026-12-13 15:35:50.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156344777489','2026-12-13 15:35:50.000000'),(25,'','CY42544844','2026-12-13 15:42:25.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156742544844','2026-12-13 15:42:25.000000'),(26,'','CY47513794','2026-12-13 15:42:31.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 1797156747513794','2026-12-13 15:42:32.000000'),(27,'\0','CY54143305','2026-12-13 15:42:40.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156754143305','2026-12-13 15:42:41.000000'),(29,'','CY72379750','2026-12-13 15:42:58.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156772379750','2026-12-13 15:42:58.000000'),(30,'','CY80699544','2026-12-13 15:43:07.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156780699544','2026-12-13 15:43:07.000000'),(31,'','CY89303500','2026-12-13 15:43:17.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156789303500','2026-12-13 15:43:17.000000'),(32,'','CY79977985','2026-12-13 15:43:26.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 179715679977985','2026-12-13 15:43:26.000000'),(33,'','CY09649407','2026-12-13 15:43:35.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156809649407','2026-12-13 15:43:35.000000'),(34,'','CY18926766','2026-12-13 15:43:45.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156818926766','2026-12-13 15:43:45.000000'),(35,'','CY23667477','2026-12-13 15:45:27.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156923667477','2026-12-13 15:45:27.000000'),(36,'','CY28775170','2026-12-13 15:45:32.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 1797156928775170','2026-12-13 15:45:35.000000'),(37,'\0','CY93757427','2026-12-13 15:45:43.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 179715693757427','2026-12-13 15:45:44.000000'),(39,'','CY54708469','2026-12-13 15:46:01.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156954708469','2026-12-13 15:46:01.000000'),(40,'','CY63573432','2026-12-13 15:46:18.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156963573432','2026-12-13 15:46:18.000000'),(41,'','CY82203324','2026-12-13 15:46:36.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156982203324','2026-12-13 15:46:36.000000'),(42,'','CY99190523','2026-12-13 15:47:01.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797156999190523','2026-12-13 15:47:01.000000'),(43,'','CY25830113','2026-12-13 15:47:29.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797157025830113','2026-12-13 15:47:29.000000'),(44,'','CY54724536','2026-12-13 15:47:59.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797157054724536','2026-12-13 15:47:59.000000'),(45,'','CY84202475','2026-12-22 23:33:09.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962584202475','2026-12-22 23:33:09.000000'),(46,'','CY91040114','2026-12-22 23:33:15.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 1797962591040114','2026-12-22 23:33:17.000000'),(47,'\0','CY99033409','2026-12-22 23:33:23.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962599033409','2026-12-22 23:33:24.000000'),(49,'','CY12299847','2026-12-22 23:33:37.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962612299847','2026-12-22 23:33:37.000000'),(50,'','CY19347964','2026-12-22 23:33:43.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962619347964','2026-12-22 23:33:43.000000'),(51,'','CY25931124','2026-12-22 23:33:51.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962625931124','2026-12-22 23:33:51.000000'),(52,'','CY33954368','2026-12-22 23:33:59.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962633954368','2026-12-22 23:33:59.000000'),(53,'','CY42063284','2026-12-22 23:34:07.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1797962642063284','2026-12-22 23:34:07.000000'),(54,'','CY64939915','2026-12-22 23:34:14.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 179796264939915','2026-12-22 23:34:14.000000'),(55,'','CY15848176','2026-12-23 10:50:21.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003215848176','2026-12-23 10:50:21.000000'),(56,'','CY23178631','2026-12-23 10:50:27.000000','Department created during Cypress automation testing.','Cypress Test Manager','Updated Department 1798003223178631','2026-12-23 10:50:30.000000'),(57,'\0','CY32478684','2026-12-23 10:50:38.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003232478684','2026-12-23 10:50:39.000000'),(59,'','CY49738651','2026-12-23 10:50:55.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003249738651','2026-12-23 10:50:55.000000'),(60,'','CY57231880','2026-12-23 10:51:02.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003257231880','2026-12-23 10:51:02.000000'),(61,'','CY64954201','2026-12-23 10:51:10.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003264954201','2026-12-23 10:51:10.000000'),(62,'','CY72519316','2026-12-23 10:51:18.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003272519316','2026-12-23 10:51:18.000000'),(63,'','CY81552957','2026-12-23 10:51:27.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003281552957','2026-12-23 10:51:27.000000'),(64,'','CY90671714','2026-12-23 10:51:36.000000','Department created during Cypress automation testing.','Cypress Test Manager','Cypress Department 1798003290671714','2026-12-23 10:51:36.000000');
/*!40000 ALTER TABLE `departments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `employees`
--

DROP TABLE IF EXISTS `employees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `employees` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `department` varchar(255) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `position` varchar(255) DEFAULT NULL,
  `salary` decimal(38,2) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `employee_code` varchar(30) DEFAULT NULL,
  `hire_date` date DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `department_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKj9xgmd0ya5jmus09o0b8pqrpb` (`email`),
  UNIQUE KEY `UKetqhw9qqnad1kyjq3ks1glw8x` (`employee_code`),
  KEY `FKgy4qe3dnqrm3ktd76sxp7n4c2` (`department_id`),
  CONSTRAINT `FKgy4qe3dnqrm3ktd76sxp7n4c2` FOREIGN KEY (`department_id`) REFERENCES `departments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `employees`
--

LOCK TABLES `employees` WRITE;
/*!40000 ALTER TABLE `employees` DISABLE KEYS */;
INSERT INTO `employees` VALUES (2,'Cypress Department 1798003281552957','sanjula@example.com','Sanjula','Dilshan','Software Engineer',70000.00,NULL,'EMP-0002','2026-12-12',NULL,'ACTIVE','2026-12-23 10:51:28.000000',63),(4,'IT','sanjula2@example.com','Sanjula','Dilshan','Software Engineer',75000.00,NULL,'EMP-0004','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:05.000000',1),(7,'DCS','sanjula.uoj@gmail.com','Sanjula','Dilshan','Student',50000.00,NULL,'EMP-0007','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:05.000000',2),(8,'DCS','sanjula@gmail.com','Dilshan','Jayarathna','Student',50000.00,NULL,'EMP-0008','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',2),(9,'df','sanjdula.uoj@gmail.com','e1','e11','dfdsdgfd',5000.00,NULL,'EMP-0009','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',3),(10,'asfdf','asd@dfsfds.vdd','san','jula','fsdfsdf',5645.00,NULL,'EMP-0010','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',4),(12,'asfddasf','sadasd@dfdsf.cd','sanjula123','Dilshan','asfasf',1000.00,NULL,'EMP-0012','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',5),(13,'gfggfdg','dfsdf@dgsd.dfg','sanjula','sadfsdsfds','fdgfdf',50000.00,NULL,'EMP-0013','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',6),(14,'dsd','dfssdf@dsgf.fgvfd','dsfdsg','dsgfg','dsgsdg',5222.00,NULL,'EMP-0014','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',7),(15,'dfgds','sdfdsf@dfdsf.sdgd','Sanjula','Dilshan','dsdg',499.86,NULL,'EMP-0015','2026-12-12',NULL,'ACTIVE','2026-12-12 15:40:06.000000',8),(17,'IT','e1@g.v','employee','e1','sgsd',546846.00,'2026-12-12 18:21:23.000000','GFGDF','2026-12-12','+94769431413','ACTIVE','2026-12-12 18:21:23.000000',1),(20,'IT','cypress.employee.1797151607815@example.com','Cypress','QA1797151607815','Software Engineer',75000.00,'2026-12-13 14:17:26.000000','EMP-0020','2026-12-13',NULL,'ACTIVE','2026-12-13 14:17:26.000000',1),(21,'IT','cypress.employee.1797152033222@example.com','Cypress','QA1797152033222','QA Engineer',50000.00,'2026-12-13 14:24:13.000000','EMP-0021','2026-12-13',NULL,'ACTIVE','2026-12-13 14:24:13.000000',1),(22,'IT','cypress.employee.1797152289136@example.com','Cypress','QA1797152289136','QA Engineer',50000.00,'2026-12-13 14:28:31.000000','EMP-0022','2026-12-13',NULL,'ACTIVE','2026-12-13 14:28:31.000000',1);
/*!40000 ALTER TABLE `employees` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `leave_balances`
--

DROP TABLE IF EXISTS `leave_balances`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `leave_balances` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `leave_type` enum('ANNUAL','CASUAL','SICK','UNPAID') NOT NULL,
  `total_allocated` int(11) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `used_days` int(11) NOT NULL,
  `leave_year` int(11) NOT NULL,
  `employee_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_leave_balance_emp_year_type` (`employee_id`,`leave_year`,`leave_type`),
  CONSTRAINT `FKmvepkwsegu6bt3ps5rfh1dx92` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=85 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `leave_balances`
--

LOCK TABLES `leave_balances` WRITE;
/*!40000 ALTER TABLE `leave_balances` DISABLE KEYS */;
INSERT INTO `leave_balances` VALUES (1,'ANNUAL',20,'2026-12-12 15:40:05.000000',0,2026,2),(2,'SICK',10,'2026-12-12 15:40:05.000000',0,2026,2),(3,'CASUAL',7,'2026-12-12 15:40:05.000000',0,2026,2),(4,'UNPAID',30,'2026-12-12 15:40:05.000000',0,2026,2),(5,'ANNUAL',20,'2026-12-12 15:40:05.000000',0,2026,4),(6,'SICK',10,'2026-12-12 15:40:05.000000',0,2026,4),(7,'CASUAL',7,'2026-12-12 15:40:05.000000',0,2026,4),(8,'UNPAID',30,'2026-12-12 15:40:05.000000',0,2026,4),(9,'ANNUAL',20,'2026-12-12 15:40:05.000000',0,2026,7),(10,'SICK',10,'2026-12-12 15:40:05.000000',0,2026,7),(11,'CASUAL',7,'2026-12-12 15:40:05.000000',0,2026,7),(12,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,7),(13,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,8),(14,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,8),(15,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,8),(16,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,8),(17,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,9),(18,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,9),(19,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,9),(20,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,9),(21,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,10),(22,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,10),(23,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,10),(24,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,10),(25,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,12),(26,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,12),(27,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,12),(28,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,12),(29,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,13),(30,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,13),(31,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,13),(32,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,13),(33,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,14),(34,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,14),(35,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,14),(36,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,14),(37,'ANNUAL',20,'2026-12-12 15:40:06.000000',0,2026,15),(38,'SICK',10,'2026-12-12 15:40:06.000000',0,2026,15),(39,'CASUAL',7,'2026-12-12 15:40:06.000000',0,2026,15),(40,'UNPAID',30,'2026-12-12 15:40:06.000000',0,2026,15),(41,'ANNUAL',20,'2026-12-12 18:21:23.000000',0,2026,17),(42,'SICK',10,'2026-12-12 18:21:23.000000',0,2026,17),(43,'CASUAL',7,'2026-12-12 18:21:23.000000',0,2026,17),(44,'UNPAID',30,'2026-12-12 18:21:23.000000',0,2026,17),(53,'ANNUAL',20,'2026-12-13 14:17:26.000000',0,2026,20),(54,'SICK',10,'2026-12-13 14:17:26.000000',0,2026,20),(55,'CASUAL',7,'2026-12-13 14:17:26.000000',0,2026,20),(56,'UNPAID',30,'2026-12-13 14:17:26.000000',0,2026,20),(57,'ANNUAL',20,'2026-12-13 14:24:13.000000',0,2026,21),(58,'SICK',10,'2026-12-13 14:24:13.000000',0,2026,21),(59,'CASUAL',7,'2026-12-13 14:24:13.000000',0,2026,21),(60,'UNPAID',30,'2026-12-13 14:24:13.000000',0,2026,21),(61,'ANNUAL',20,'2026-12-13 14:28:31.000000',0,2026,22),(62,'SICK',10,'2026-12-13 14:28:31.000000',0,2026,22),(63,'CASUAL',7,'2026-12-13 14:28:31.000000',0,2026,22),(64,'UNPAID',30,'2026-12-13 14:28:31.000000',0,2026,22),(73,'ANNUAL',20,'2026-12-13 16:08:17.000000',0,2027,2),(74,'SICK',10,'2026-12-13 16:08:17.000000',0,2027,2),(75,'CASUAL',7,'2026-12-13 16:08:17.000000',0,2027,2),(76,'UNPAID',30,'2026-12-23 10:53:12.000000',8,2027,2);
/*!40000 ALTER TABLE `leave_balances` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `leave_requests`
--

DROP TABLE IF EXISTS `leave_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `leave_requests` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `end_date` date NOT NULL,
  `leave_type` enum('ANNUAL','CASUAL','SICK','UNPAID') NOT NULL,
  `reason` varchar(500) NOT NULL,
  `review_comment` varchar(500) DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `reviewed_by` varchar(150) DEFAULT NULL,
  `start_date` date NOT NULL,
  `status` enum('APPROVED','CANCELLED','PENDING','REJECTED') NOT NULL,
  `total_days` int(11) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `employee_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrxff2xg1kffbjfh5maxwoqyhw` (`employee_id`),
  CONSTRAINT `FKrxff2xg1kffbjfh5maxwoqyhw` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `leave_requests`
--

LOCK TABLES `leave_requests` WRITE;
/*!40000 ALTER TABLE `leave_requests` DISABLE KEYS */;
INSERT INTO `leave_requests` VALUES (1,'2026-12-13 16:08:17.000000','2027-03-30','UNPAID','Cypress leave test 1797158295766',NULL,NULL,NULL,'2027-03-29','PENDING',2,'2026-12-13 16:08:17.000000',2),(2,'2026-12-13 16:08:23.000000','2027-02-24','UNPAID','Cypress leave test 1797158299471','Approved by Cypress automated test','2026-12-13 16:08:25.000000','admin@employeehub.local','2027-02-23','APPROVED',2,'2026-12-13 16:08:25.000000',2),(3,'2026-12-13 16:08:29.000000','2027-02-05','UNPAID','Cypress leave test 1797158306851','Rejected by Cypress automated test','2026-12-13 16:08:30.000000','admin@employeehub.local','2027-02-04','REJECTED',2,'2026-12-13 16:08:30.000000',2),(4,'2026-12-13 16:08:34.000000','2027-03-07','UNPAID','Cypress leave test 1797158311778',NULL,NULL,NULL,'2027-03-06','CANCELLED',2,'2026-12-13 16:08:34.000000',2),(5,'2026-12-13 16:08:39.000000','2027-02-26','UNPAID','Cypress leave test 1797158316326',NULL,NULL,NULL,'2027-02-25','PENDING',2,'2026-12-13 16:08:39.000000',2),(6,'2026-12-13 16:08:48.000000','2027-01-20','UNPAID','Cypress leave test 1797158325940',NULL,NULL,NULL,'2027-01-19','PENDING',2,'2026-12-13 16:08:48.000000',2),(7,'2026-12-13 16:08:56.000000','2027-01-26','UNPAID','Cypress leave test 1797158333741',NULL,NULL,NULL,'2027-01-25','PENDING',2,'2026-12-13 16:08:56.000000',2),(8,'2026-12-13 16:11:57.000000','2027-02-10','UNPAID','Cypress leave test 1797158513795',NULL,NULL,NULL,'2027-02-09','PENDING',2,'2026-12-13 16:11:57.000000',2),(9,'2026-12-13 16:12:04.000000','2027-02-28','UNPAID','Cypress leave test 1797158520419','Approved by Cypress automated test','2026-12-13 16:12:06.000000','admin@employeehub.local','2027-02-27','APPROVED',2,'2026-12-13 16:12:06.000000',2),(10,'2026-12-13 16:12:11.000000','2027-03-06','UNPAID','Cypress leave test 1797158529097','Rejected by Cypress automated test','2026-12-13 16:12:14.000000','admin@employeehub.local','2027-03-05','REJECTED',2,'2026-12-13 16:12:14.000000',2),(11,'2026-12-13 16:12:19.000000','2027-03-07','UNPAID','Cypress leave test 1797158536740',NULL,NULL,NULL,'2027-03-06','CANCELLED',2,'2026-12-13 16:12:19.000000',2),(12,'2026-12-13 16:12:25.000000','2027-04-08','UNPAID','Cypress leave test 1797158541878',NULL,NULL,NULL,'2027-04-07','PENDING',2,'2026-12-13 16:12:25.000000',2),(13,'2026-12-13 16:12:31.000000','2027-01-17','UNPAID','Cypress leave test 1797158548715',NULL,NULL,NULL,'2027-01-16','PENDING',2,'2026-12-13 16:12:31.000000',2),(14,'2026-12-13 16:12:38.000000','2027-04-13','UNPAID','Cypress leave test 1797158554640',NULL,NULL,NULL,'2027-04-12','PENDING',2,'2026-12-13 16:12:38.000000',2),(15,'2026-12-22 23:35:37.000000','2027-02-12','UNPAID','Cypress leave test 1797962734560',NULL,NULL,NULL,'2027-02-11','PENDING',2,'2026-12-22 23:35:37.000000',2),(16,'2026-12-22 23:35:42.000000','2027-04-10','UNPAID','Cypress leave test 1797962739841','Approved by Cypress automated test','2026-12-22 23:35:43.000000','admin@employeehub.local','2027-04-09','APPROVED',2,'2026-12-22 23:35:43.000000',2),(17,'2026-12-22 23:35:48.000000','2027-02-01','UNPAID','Cypress leave test 1797962745582','Rejected by Cypress automated test','2026-12-22 23:35:50.000000','admin@employeehub.local','2027-01-31','REJECTED',2,'2026-12-22 23:35:50.000000',2),(18,'2026-12-22 23:36:14.000000','2027-01-22','UNPAID','Cypress leave test 1797962772227',NULL,NULL,NULL,'2027-01-21','PENDING',2,'2026-12-22 23:36:14.000000',2),(19,'2026-12-22 23:36:20.000000','2027-03-06','UNPAID','Cypress leave test 1797962778505',NULL,NULL,NULL,'2027-03-05','PENDING',2,'2026-12-22 23:36:20.000000',2),(20,'2026-12-22 23:36:27.000000','2027-04-25','UNPAID','Cypress leave test 1797962784623',NULL,NULL,NULL,'2027-04-24','PENDING',2,'2026-12-22 23:36:27.000000',2),(21,'2026-12-23 10:53:04.000000','2027-02-17','UNPAID','Cypress leave test 1798003381184',NULL,NULL,NULL,'2027-02-16','PENDING',2,'2026-12-23 10:53:04.000000',2),(22,'2026-12-23 10:53:10.000000','2027-04-30','UNPAID','Cypress leave test 1798003386999','Approved by Cypress automated test','2026-12-23 10:53:12.000000','admin@employeehub.local','2027-04-29','APPROVED',2,'2026-12-23 10:53:12.000000',2),(23,'2026-12-23 10:53:18.000000','2027-01-28','UNPAID','Cypress leave test 1798003395234','Rejected by Cypress automated test','2026-12-23 10:53:20.000000','admin@employeehub.local','2027-01-27','REJECTED',2,'2026-12-23 10:53:20.000000',2),(24,'2026-12-23 10:53:45.000000','2027-03-10','UNPAID','Cypress leave test 1798003422718',NULL,NULL,NULL,'2027-03-09','PENDING',2,'2026-12-23 10:53:45.000000',2),(25,'2026-12-23 10:53:52.000000','2027-03-25','UNPAID','Cypress leave test 1798003429547',NULL,NULL,NULL,'2027-03-24','PENDING',2,'2026-12-23 10:53:52.000000',2),(26,'2026-12-23 10:53:59.000000','2027-02-03','UNPAID','Cypress leave test 1798003436506',NULL,NULL,NULL,'2027-02-02','PENDING',2,'2026-12-23 10:53:59.000000',2);
/*!40000 ALTER TABLE `leave_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_otps`
--

DROP TABLE IF EXISTS `password_reset_otps`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `password_reset_otps` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attempts` int(11) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `otp_hash` varchar(255) NOT NULL,
  `used` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_password_reset_otp_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_otps`
--

LOCK TABLES `password_reset_otps` WRITE;
/*!40000 ALTER TABLE `password_reset_otps` DISABLE KEYS */;
INSERT INTO `password_reset_otps` VALUES (1,0,'2026-12-22 22:11:32.000000','jayarathnad83@gmail.com','2026-12-22 22:21:32.000000','$2a$10$B0jFHEXmpi0KMzkCQ1cTqOYXlVOlKPV9YERzj/TtxlxM8yVd16lTS','\0');
/*!40000 ALTER TABLE `password_reset_otps` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_tokens`
--

DROP TABLE IF EXISTS `password_reset_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `password_reset_tokens` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token_hash` varchar(64) NOT NULL,
  `used` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKajre85ybxavf1tt4omkrs5p6g` (`token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_tokens`
--

LOCK TABLES `password_reset_tokens` WRITE;
/*!40000 ALTER TABLE `password_reset_tokens` DISABLE KEYS */;
/*!40000 ALTER TABLE `password_reset_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `salary_records`
--

DROP TABLE IF EXISTS `salary_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `salary_records` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `allowances` decimal(12,2) NOT NULL,
  `base_salary` decimal(12,2) NOT NULL,
  `bonus` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `deductions` decimal(12,2) NOT NULL,
  `net_salary` decimal(12,2) NOT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `pay_month` int(11) NOT NULL,
  `pay_year` int(11) NOT NULL,
  `payment_date` date DEFAULT NULL,
  `payment_status` enum('PAID','PENDING') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `employee_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_salary_emp_month_year` (`employee_id`,`pay_month`,`pay_year`),
  CONSTRAINT `FKdglsilrqla44otqyp86elb7el` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `salary_records`
--

LOCK TABLES `salary_records` WRITE;
/*!40000 ALTER TABLE `salary_records` DISABLE KEYS */;
INSERT INTO `salary_records` VALUES (1,100.00,75000.00,50.00,'2026-12-13 16:19:59.000000',25.00,75125.00,'Cypress salary test 1797158996669',5,2026,NULL,'PENDING','2026-12-13 16:19:59.000000',4),(2,250.00,50000.00,50.00,'2026-12-13 16:20:03.000000',25.00,50275.00,'Cypress salary test 1797159000858',3,2026,NULL,'PENDING','2026-12-13 16:20:04.000000',8),(3,100.00,75000.00,50.00,'2026-12-13 16:20:08.000000',25.00,75125.00,'Cypress salary test 1797159005774',9,2026,'2026-12-13','PAID','2026-12-13 16:20:08.000000',20),(5,100.00,499.86,50.00,'2026-12-13 16:20:20.000000',25.00,624.86,'Cypress salary test 1797159016297',12,2026,NULL,'PENDING','2026-12-13 16:20:20.000000',15),(6,100.00,50000.00,50.00,'2026-12-13 16:20:26.000000',25.00,50125.00,'Cypress salary test 1797159022755',2,2026,NULL,'PENDING','2026-12-13 16:20:26.000000',21),(7,100.00,546846.00,50.00,'2026-12-13 16:20:33.000000',25.00,546971.00,'Cypress salary test 1797159028852',8,2026,NULL,'PENDING','2026-12-13 16:20:33.000000',17),(8,100.00,499.86,50.00,'2026-12-13 16:20:40.000000',25.00,624.86,'Cypress salary test 1797159036471',2,2026,NULL,'PENDING','2026-12-13 16:20:40.000000',15),(9,100.00,1000.00,50.00,'2026-12-23 10:54:45.000000',25.00,1125.00,'Cypress salary test 1798003481257',2,2026,NULL,'PENDING','2026-12-23 10:54:45.000000',12),(10,250.00,50000.00,50.00,'2026-12-23 10:54:51.000000',25.00,50275.00,'Cypress salary test 1798003487697',1,2026,NULL,'PENDING','2026-12-23 10:54:52.000000',8),(11,100.00,50000.00,50.00,'2026-12-23 10:54:59.000000',25.00,50125.00,'Cypress salary test 1798003495048',2,2026,'2026-12-23','PAID','2026-12-23 10:54:59.000000',8),(13,100.00,50000.00,50.00,'2026-12-23 10:55:16.000000',25.00,50125.00,'Cypress salary test 1798003512360',4,2026,NULL,'PENDING','2026-12-23 10:55:16.000000',7),(14,100.00,1000.00,50.00,'2026-12-23 10:55:24.000000',25.00,1125.00,'Cypress salary test 1798003520678',6,2026,NULL,'PENDING','2026-12-23 10:55:24.000000',12),(15,100.00,75000.00,50.00,'2026-12-23 10:55:31.000000',25.00,75125.00,'Cypress salary test 1798003527826',9,2026,NULL,'PENDING','2026-12-23 10:55:31.000000',4),(16,100.00,5222.00,50.00,'2026-12-23 10:55:38.000000',25.00,5347.00,'Cypress salary test 1798003534794',4,2026,NULL,'PENDING','2026-12-23 10:55:38.000000',14),(17,100.00,50000.00,50.00,'2026-12-23 11:08:28.000000',25.00,50125.00,'Cypress salary test 1798004303119',7,2026,NULL,'PENDING','2026-12-23 11:08:28.000000',22),(18,250.00,75000.00,50.00,'2026-12-23 11:08:36.000000',25.00,75275.00,'Cypress salary test 1798004310789',1,2026,NULL,'PENDING','2026-12-23 11:08:37.000000',20),(19,100.00,70000.00,50.00,'2026-12-23 11:08:44.000000',25.00,70125.00,'Cypress salary test 1798004320174',5,2026,NULL,'PENDING','2026-12-23 11:08:44.000000',2),(21,100.00,50000.00,50.00,'2026-12-23 11:09:04.000000',25.00,50125.00,'Cypress salary test 1798004340944',9,2026,NULL,'PENDING','2026-12-23 11:09:04.000000',7),(22,100.00,5222.00,50.00,'2026-12-23 11:09:11.000000',25.00,5347.00,'Cypress salary test 1798004348201',5,2026,NULL,'PENDING','2026-12-23 11:09:11.000000',14),(23,100.00,70000.00,50.00,'2026-12-23 11:09:19.000000',25.00,70125.00,'Cypress salary test 1798004356267',7,2026,NULL,'PENDING','2026-12-23 11:09:19.000000',2),(24,100.00,5000.00,50.00,'2026-12-23 11:09:28.000000',25.00,5125.00,'Cypress salary test 1798004364282',1,2026,NULL,'PENDING','2026-12-23 11:09:28.000000',9),(25,100.00,1000.00,50.00,'2026-12-23 11:38:08.000000',25.00,1125.00,'Cypress salary test 1798006084766',10,2026,NULL,'PENDING','2026-12-23 11:38:08.000000',12),(26,100.00,5645.00,50.00,'2026-12-23 11:38:14.000000',25.00,5770.00,'Cypress salary test 1798006090951',2,2026,NULL,'PENDING','2026-12-23 11:38:14.000000',10),(27,100.00,1000.00,50.00,'2026-12-23 11:38:23.000000',25.00,1125.00,'Cypress salary test 1798006097163',7,2026,NULL,'PENDING','2026-12-23 11:38:23.000000',12),(28,100.00,50000.00,50.00,'2026-12-23 11:38:55.000000',25.00,50125.00,'Cypress salary test 1798006131189',6,2026,NULL,'PENDING','2026-12-23 11:38:55.000000',21),(29,100.00,70000.00,50.00,'2026-12-23 11:39:02.000000',25.00,70125.00,'Cypress salary test 1798006136789',12,2026,NULL,'PENDING','2026-12-23 11:39:02.000000',2),(30,100.00,5000.00,50.00,'2026-12-23 11:39:11.000000',25.00,5125.00,'Cypress salary test 1798006145734',3,2026,NULL,'PENDING','2026-12-23 11:39:11.000000',9),(31,100.00,50000.00,50.00,'2026-12-23 11:39:21.000000',25.00,50125.00,'Cypress salary test 1798006155062',10,2026,NULL,'PENDING','2026-12-23 11:39:21.000000',22);
/*!40000 ALTER TABLE `salary_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','EMPLOYEE','HR') NOT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'2026-12-11 20:22:03.000000','john@example.com','John Smith','$2a$10$d/Lt/rHUlVSQYFc/m4driebF5wc0vkPNPR0VDpldRDg90UnAGcclu','EMPLOYEE','APPROVED','2026-12-12 14:58:56.000000'),(2,'2026-12-11 21:19:28.000000','admin@employeehub.local','System Administrator','$2a$10$owXk7UXnMKZzaHqEkE.z2.KcQ2Vm/7VOyW/gOdy1WR1Srv2tsGTcK','ADMIN','APPROVED','2026-12-12 17:29:14.000000'),(3,'2026-12-11 22:10:08.000000','testemployee@example.com','Test Employee','$2a$10$4Si8K0XNzZvATEiV7VyVd.RbWjJZw2lDg6G55d1Ke40iSLFW510tG','EMPLOYEE','APPROVED','2026-12-12 15:07:54.000000'),(4,'2026-12-12 15:13:49.000000','rejectedemployee@example.com','Rejected Employee','$2a$10$OUR.V7gz15ud38FV3yxasus1VDYppHztULCT1ClRwANsru/0LcZOy','HR','REJECTED','2026-12-12 15:56:43.000000'),(5,'2026-12-12 15:24:22.000000','hrtest@example.com','HR Test User','$2a$10$3EkM8blJnINWawQofXRPEeWaZrgIp0Id123KoJmiDwX8W85GRKM5.','EMPLOYEE','APPROVED','2026-12-12 15:56:54.000000'),(6,'2026-12-12 15:52:26.000000','sanjula.uoj@gmail.com','Sanjula','$2a$10$8RGvOW3LvIDZlR0Z2ZMgl.dA4RBSZj0M6pd0v/2/krsxehMxey832','EMPLOYEE','APPROVED','2026-12-12 15:55:40.000000'),(7,'2026-12-22 22:09:32.000000','jayarathnad83@gmail.com','sanjula','$2a$10$zCr6e5Q7oT3SShexGUY7hOSAzquTIvTMyzGzUTKTZQ4gmDIjTotCK','ADMIN','APPROVED','2026-12-22 22:11:06.000000');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'employeehub_db'
--

--
-- Dumping routines for database 'employeehub_db'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-23 12:07:40
