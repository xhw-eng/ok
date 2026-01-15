-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: localhost    Database: drug_management_system
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `distribution_records`
--

DROP TABLE IF EXISTS `distribution_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `distribution_records` (
  `distribution_id` varchar(20) NOT NULL,
  `drug_id` varchar(20) NOT NULL,
  `subject_id` varchar(20) NOT NULL,
  `quantity` int NOT NULL,
  `distribute_date` datetime DEFAULT CURRENT_TIMESTAMP,
  `plan_dosage` double DEFAULT NULL,
  `plan_frequency` varchar(20) DEFAULT NULL,
  `plan_duration` int DEFAULT NULL,
  `researcher_id` varchar(20) DEFAULT NULL,
  `notes` text,
  PRIMARY KEY (`distribution_id`),
  KEY `drug_id` (`drug_id`),
  KEY `researcher_id` (`researcher_id`),
  CONSTRAINT `distribution_records_ibfk_1` FOREIGN KEY (`drug_id`) REFERENCES `drug_info` (`drug_id`),
  CONSTRAINT `distribution_records_ibfk_2` FOREIGN KEY (`researcher_id`) REFERENCES `system_users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `distribution_records`
--

LOCK TABLES `distribution_records` WRITE;
/*!40000 ALTER TABLE `distribution_records` DISABLE KEYS */;
INSERT INTO `distribution_records` VALUES ('DIS001','D001','S001',14,'2026-01-06 09:00:00',100,'daily',14,'researcher001','常规分配'),('DIS002','D002','S002',7,'2026-01-06 09:30:00',5,'daily',7,'researcher001','儿童用药'),('DIS003','D003','S003',10,'2026-01-06 10:15:00',100,'twice',5,'admin001','抗菌治疗'),('DIS004','D004','S004',3,'2026-01-06 11:00:00',500,'once',3,'staff001','补液治疗'),('DIS005','D005','S005',14,'2026-01-06 14:30:00',10,'daily',10,'researcher001','祛痰治疗'),('DIS006','D001','S001',7,'2025-01-10 17:12:12',100,'daily',7,'staff001','常规用药');
/*!40000 ALTER TABLE `distribution_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `drug_info`
--

DROP TABLE IF EXISTS `drug_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `drug_info` (
  `drug_id` varchar(20) NOT NULL,
  `drug_name` varchar(100) NOT NULL,
  `specification` varchar(50) DEFAULT NULL,
  `dosage_form` varchar(50) DEFAULT NULL,
  `manufacturer` varchar(100) DEFAULT NULL,
  `batch_number` varchar(50) DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `project_id` varchar(20) DEFAULT NULL,
  `description` text,
  `is_deleted` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`drug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `drug_info`
--

LOCK TABLES `drug_info` WRITE;
/*!40000 ALTER TABLE `drug_info` DISABLE KEYS */;
INSERT INTO `drug_info` VALUES ('D001','阿司匹林','100mg/片','药剂','拜耳医药','B202501','2027-12-31','P001','用于缓解轻至中度疼痛',0),('D002','布洛芬混悬液','100ml:2g','混悬液','美林制药','M202503','2028-06-30','P002','儿童退烧专用',0),('D003','头孢克肟胶囊','100mg/粒','片剂','辉瑞制药','H202505','2027-09-15','P001','抗菌消炎药物',0),('D004','葡萄糖注射液','500ml:25g','注射剂','恒瑞医药','H202507','2028-03-20','P003','补充能量和体液',0),('D005','盐酸氨溴索口服溶液','100ml:30mg','口服溶液','勃林格殷格翰','B202509','2027-11-10','P002','祛痰止咳',0);
/*!40000 ALTER TABLE `drug_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `inventory_id` varchar(20) NOT NULL,
  `drug_id` varchar(20) NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `warehouse` varchar(50) DEFAULT NULL,
  `min_stock` int DEFAULT '0',
  `last_updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`inventory_id`),
  KEY `drug_id` (`drug_id`),
  CONSTRAINT `inventory_ibfk_1` FOREIGN KEY (`drug_id`) REFERENCES `drug_info` (`drug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
INSERT INTO `inventory` VALUES ('I001','D001',560,'一号仓库',100,'2026-01-08 18:59:38'),('I002','D002',300,'一号仓库',80,'2026-01-05 11:15:00'),('I003','D003',200,'二号仓库',50,'2026-01-05 14:20:00'),('I004','D004',150,'二号仓库',40,'2026-01-05 15:40:00'),('I005','D005',400,'三号仓库',90,'2026-01-05 16:10:00'),('I006','D001',80,'四号仓库',100,'2026-01-08 19:25:03'),('I007','D005',100,'五号仓库',20,'2026-01-08 18:56:30');
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medication_records`
--

DROP TABLE IF EXISTS `medication_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medication_records` (
  `record_id` varchar(20) NOT NULL,
  `distribution_id` varchar(20) NOT NULL,
  `take_date` datetime NOT NULL,
  `dosage` double DEFAULT NULL,
  `batch_number` varchar(50) DEFAULT NULL,
  `operator` varchar(50) DEFAULT NULL,
  `reaction` text,
  PRIMARY KEY (`record_id`),
  KEY `distribution_id` (`distribution_id`),
  CONSTRAINT `medication_records_ibfk_1` FOREIGN KEY (`distribution_id`) REFERENCES `distribution_records` (`distribution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medication_records`
--

LOCK TABLES `medication_records` WRITE;
/*!40000 ALTER TABLE `medication_records` DISABLE KEYS */;
INSERT INTO `medication_records` VALUES ('MR001','DIS001','2026-01-06 09:30:00',100,'B202501','李护士','无明显不良反应'),('MR002','DIS001','2026-01-07 09:15:00',100,'B202501','李护士','正常'),('MR003','DIS002','2026-01-06 10:00:00',5,'M202503','王护士','退烧效果良好'),('MR004','DIS003','2026-01-06 10:30:00',100,'H202505','张护士','无不适'),('MR005','DIS003','2026-01-06 18:30:00',100,'H202505','张护士','正常'),('MR006','DIS004','2026-01-06 11:30:00',500,'H202507','刘护士','输液顺利'),('MR007','DIS005','2026-01-06 15:00:00',10,'B202509','赵护士','祛痰效果明显'),('MR008','DIS001','2026-01-06 09:30:00',90,'B202501','李护士','无明显不良反应');
/*!40000 ALTER TABLE `medication_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_in_records`
--

DROP TABLE IF EXISTS `stock_in_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_in_records` (
  `stock_in_id` varchar(20) NOT NULL,
  `drug_id` varchar(20) NOT NULL,
  `quantity` int NOT NULL,
  `batch_number` varchar(50) DEFAULT NULL,
  `stock_in_date` datetime DEFAULT CURRENT_TIMESTAMP,
  `handler` varchar(50) DEFAULT NULL,
  `notes` text,
  PRIMARY KEY (`stock_in_id`),
  KEY `drug_id` (`drug_id`),
  CONSTRAINT `stock_in_records_ibfk_1` FOREIGN KEY (`drug_id`) REFERENCES `drug_info` (`drug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_in_records`
--

LOCK TABLES `stock_in_records` WRITE;
/*!40000 ALTER TABLE `stock_in_records` DISABLE KEYS */;
INSERT INTO `stock_in_records` VALUES ('I006','D001',60,'B202512','2026-01-08 18:59:38','staff001','补充四号仓库库存'),('SI001','D001',500,'B202501','2026-01-05 10:00:00','staff001','初始入库（采购）'),('SI002','D002',300,'M202503','2026-01-05 11:00:00','staff001','初始入库（采购）'),('SI003','D003',200,'H202505','2026-01-05 14:00:00','staff001','初始入库（采购）'),('SI004','D004',150,'H202507','2026-01-05 15:00:00','staff001','初始入库（采购）'),('SI005','D005',400,'B202509','2026-01-05 16:00:00','staff001','初始入库（采购）'),('SI006','D001',60,'B202512','2026-01-08 19:23:02','staff001','补充库存');
/*!40000 ALTER TABLE `stock_in_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_out_records`
--

DROP TABLE IF EXISTS `stock_out_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_out_records` (
  `stock_out_id` varchar(20) NOT NULL,
  `drug_id` varchar(20) NOT NULL,
  `quantity` int NOT NULL,
  `purpose` varchar(20) NOT NULL,
  `related_id` varchar(20) DEFAULT NULL,
  `stock_out_date` datetime DEFAULT CURRENT_TIMESTAMP,
  `handler` varchar(50) DEFAULT NULL,
  `receiver` varchar(50) DEFAULT NULL,
  `notes` text,
  PRIMARY KEY (`stock_out_id`),
  KEY `drug_id` (`drug_id`),
  CONSTRAINT `stock_out_records_ibfk_1` FOREIGN KEY (`drug_id`) REFERENCES `drug_info` (`drug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_out_records`
--

LOCK TABLES `stock_out_records` WRITE;
/*!40000 ALTER TABLE `stock_out_records` DISABLE KEYS */;
INSERT INTO `stock_out_records` VALUES ('GI006','D001',60,'分配用药','DiS006','2026-01-08 19:25:03','staff001','staff001','用于平衡仓库容量'),('SO001','D001',14,'分配用药','DIS001','2026-01-06 08:30:00','staff001','researcher001','用于S001受试者用药'),('SO002','D002',7,'分配用药','DIS002','2026-01-06 09:00:00','staff001','researcher001','用于S002受试者用药'),('SO003','D003',10,'分配用药','DIS003','2026-01-06 10:00:00','staff001','admin001','用于S003受试者用药'),('SO004','D004',3,'分配用药','DIS004','2026-01-06 10:30:00','staff001','staff001','用于S004受试者用药'),('SO005','D005',14,'分配用药','DIS005','2026-01-06 14:00:00','staff001','researcher001','用于S005受试者用药');
/*!40000 ALTER TABLE `stock_out_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_permission`
--

DROP TABLE IF EXISTS `sys_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_permission` (
  `perm_id` int NOT NULL AUTO_INCREMENT,
  `perm_name` varchar(50) NOT NULL,
  `perm_code` varchar(50) NOT NULL,
  `perm_desc` varchar(200) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`perm_id`),
  UNIQUE KEY `perm_code` (`perm_code`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_permission`
--

LOCK TABLES `sys_permission` WRITE;
/*!40000 ALTER TABLE `sys_permission` DISABLE KEYS */;
INSERT INTO `sys_permission` VALUES (1,'药物信息管理','drug:manage','查看/新增/修改药物信息','2026-01-10 20:02:41'),(2,'库存管理','inventory:manage','查看/预警/入库/出库库存','2026-01-10 20:02:41'),(3,'分配记录管理','distribution:manage','查看/新增分配记录','2026-01-10 20:02:41'),(4,'用药记录管理','medication:manage','查看/新增用药记录','2026-01-10 20:02:41'),(5,'查询统计','statistics:view','查看统计数据','2026-01-10 20:02:41'),(6,'用户管理','user:manage','新增/修改/禁用系统用户','2026-01-10 20:02:41'),(7,'系统日志查看','log:view','查看系统操作日志','2026-01-10 20:02:41');
/*!40000 ALTER TABLE `sys_permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `role_id` int NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  `role_desc` varchar(200) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `role_name` (`role_name`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (1,'系统管理员','拥有所有功能权限','2026-01-10 20:02:38'),(2,'库管','仅管理库存、入库、出库相关功能','2026-01-10 20:02:38'),(3,'研究人员','仅查看/录入药物分配、用药记录','2026-01-10 20:02:38');
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_perm`
--

DROP TABLE IF EXISTS `sys_role_perm`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_perm` (
  `id` int NOT NULL AUTO_INCREMENT,
  `role_id` int NOT NULL,
  `perm_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`,`perm_id`),
  KEY `perm_id` (`perm_id`),
  CONSTRAINT `sys_role_perm_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE CASCADE,
  CONSTRAINT `sys_role_perm_ibfk_2` FOREIGN KEY (`perm_id`) REFERENCES `sys_permission` (`perm_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_perm`
--

LOCK TABLES `sys_role_perm` WRITE;
/*!40000 ALTER TABLE `sys_role_perm` DISABLE KEYS */;
INSERT INTO `sys_role_perm` VALUES (1,1,1),(2,1,2),(3,1,3),(4,1,4),(5,1,5),(6,1,6),(7,1,7),(8,2,1),(9,2,2),(10,2,5),(11,3,1),(12,3,3),(13,3,4),(14,3,5);
/*!40000 ALTER TABLE `sys_role_perm` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_users`
--

DROP TABLE IF EXISTS `system_users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `system_users` (
  `user_id` varchar(32) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `real_name` varchar(50) DEFAULT NULL,
  `role` varchar(20) NOT NULL DEFAULT '未知角色' COMMENT '角色名称（系统管理员/库管/研究人员）',
  `contact` varchar(50) DEFAULT NULL,
  `role_id` int DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `system_users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_users`
--

LOCK TABLES `system_users` WRITE;
/*!40000 ALTER TABLE `system_users` DISABLE KEYS */;
INSERT INTO `system_users` VALUES ('15b076ab893a41ee913d354db03cf4e4','oppo','e10adc3949ba59abbe56e057f20f883e','123456','未知角色',NULL,1),('admin001','admin','e10adc3949ba59abbe56e057f20f883e','系统管理员','系统管理员','admin@example.com',1),('cd34cec444334beb8884132647957745','apple','6a70fef021f72de2ed7b81569747688e','123456','未知角色',NULL,1),('researcher001','researcher','e10adc3949ba59abbe56e057f20f883e','研究人员','研究人员','researcher@example.com',3),('staff001','staff','e10adc3949ba59abbe56e057f20f883e','库管','库管','staff@example.com',2);
/*!40000 ALTER TABLE `system_users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-10 20:53:40
