-- MySQL dump 10.13  Distrib 8.0.37, for Win64 (x86_64)
--
-- Host: localhost    Database: fruitshop
-- ------------------------------------------------------
-- Server version	8.0.37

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
-- Table structure for table `app_user`
--

DROP TABLE IF EXISTS `app_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(32) NOT NULL DEFAULT 'ROLE_USER',
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_user_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `app_user`
--

LOCK TABLES `app_user` WRITE;
/*!40000 ALTER TABLE `app_user` DISABLE KEYS */;
INSERT INTO `app_user` VALUES (1,'user001','$2a$10$MJkr1fNqFdObbaBXptxshuKsIO8njLdRFsU1FfhD3y3myZJRAShiq','ROLE_USER',1,'2025-12-22 09:13:55','2025-12-23 15:28:02'),(2,'admin','$2a$10$MJkr1fNqFdObbaBXptxshuKsIO8njLdRFsU1FfhD3y3myZJRAShiq','ROLE_ADMIN',1,'2025-12-22 15:42:29','2025-12-22 15:42:29'),(3,'user002','$2a$10$2y6Phzhqrlm7JQqi4Smnx.UKKJtb9l93AnP0ozFfR6x0Tyv5uoMQy','ROLE_USER',1,'2025-12-22 16:13:25','2025-12-22 16:14:02'),(4,'user003','$2a$10$jHVy2WDWcOp.Qu0d5kNjRunTpNZr38Qe4uzFCBAokPTviAqhqD0YK','ROLE_USER',0,'2026-01-04 09:33:41','2026-01-04 09:53:22');
/*!40000 ALTER TABLE `app_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_item`
--

DROP TABLE IF EXISTS `cart_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `sku_id` bigint DEFAULT NULL,
  `quantity` int NOT NULL,
  `checked` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cart_user_product_sku` (`user_id`,`product_id`,`sku_id`),
  KEY `fk_cart_product` (`product_id`),
  KEY `fk_cart_sku` (`sku_id`),
  KEY `idx_cart_user` (`user_id`),
  CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  CONSTRAINT `fk_cart_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_item`
--

LOCK TABLES `cart_item` WRITE;
/*!40000 ALTER TABLE `cart_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint DEFAULT NULL,
  `name` varchar(64) NOT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_parent_name` (`parent_id`,`name`),
  KEY `idx_category_status` (`status`),
  KEY `idx_category_sort` (`sort_order`),
  CONSTRAINT `fk_category_parent` FOREIGN KEY (`parent_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,NULL,'时令鲜果',1,1,'2025-12-23 14:54:12'),(2,NULL,'进口精品',2,1,'2025-12-23 14:54:12'),(3,NULL,'柑橘专区',3,1,'2025-12-23 14:54:12'),(4,NULL,'热带风情',4,1,'2025-12-23 14:54:12'),(5,NULL,'有机鲜食',5,1,'2025-12-23 14:54:12'),(6,NULL,'鲜切果盒',6,1,'2025-12-23 14:54:12');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','<< Flyway Baseline >>','BASELINE','<< Flyway Baseline >>',NULL,'root','2025-12-20 15:57:44',0,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_item`
--

DROP TABLE IF EXISTS `order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `sku_id` bigint DEFAULT NULL,
  `quantity` int NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_order_item_product` (`product_id`),
  KEY `fk_order_item_sku` (`sku_id`),
  KEY `idx_order_item_order` (`order_id`),
  CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_order_item_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  CONSTRAINT `fk_order_item_sku` FOREIGN KEY (`sku_id`) REFERENCES `product_sku` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_item`
--

LOCK TABLES `order_item` WRITE;
/*!40000 ALTER TABLE `order_item` DISABLE KEYS */;
INSERT INTO `order_item` VALUES (1,1,1,2,2,69.90,'2025-12-23 15:25:08'),(2,2,1,1,1,39.90,'2025-12-26 13:07:15'),(3,2,2,3,1,29.90,'2025-12-26 13:07:15'),(4,3,1,1,4,39.90,'2026-01-04 09:43:47'),(5,4,3,5,1,24.90,'2026-01-04 09:45:06');
/*!40000 ALTER TABLE `order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `total_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `pay_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `address_snapshot_json` json DEFAULT NULL,
  `shipped_at` datetime DEFAULT NULL,
  `tracking_no` varchar(64) DEFAULT NULL,
  `carrier` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_orders_user` (`user_id`),
  KEY `idx_orders_status` (`status`),
  KEY `idx_orders_created` (`created_at`),
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,1,3,139.80,139.80,'{\"phone\": \"012345678\", \"receiver\": \"李四\", \"addressId\": 2, \"fullAddress\": \"福建省 福州市 闽侯县 高新\"}',NULL,NULL,NULL,'2025-12-23 15:25:08','2025-12-23 15:25:40'),(2,1,3,69.80,69.80,'{\"phone\": \"012345678\", \"receiver\": \"黄俊斐\", \"addressId\": 2, \"fullAddress\": \"福建省 福州市 闽侯县 高新\"}',NULL,NULL,NULL,'2025-12-26 13:07:15','2025-12-29 09:27:29'),(3,1,3,159.60,159.60,'{\"phone\": \"012345678\", \"receiver\": \"李四\", \"addressId\": 2, \"fullAddress\": \"浙江省 杭州市 滨江区 浙江机电职业技术大学\"}',NULL,NULL,NULL,'2026-01-04 09:43:47','2026-01-04 09:47:04'),(4,1,4,24.90,24.90,'{\"phone\": \"012345678\", \"receiver\": \"李四\", \"addressId\": 2, \"fullAddress\": \"浙江省 杭州市 滨江区 浙江机电职业技术大学\"}',NULL,NULL,NULL,'2026-01-04 09:45:06','2026-01-04 09:45:38');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL,
  `name` varchar(128) NOT NULL,
  `description` text,
  `price` decimal(10,2) NOT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `cover_url` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_category` (`category_id`),
  KEY `idx_product_status` (`status`),
  FULLTEXT KEY `ft_product_name_desc` (`name`,`description`),
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product`
--

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (1,1,'赣南脐橙 2.5kg 精选装','果园直采赣南脐橙，皮薄汁多，甜中带微酸，富含维生素C，适合全家共享。\n',39.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:00:34','2025-12-23 15:20:53'),(2,1,'奶油草莓 500g 礼盒','当季奶油草莓，颗颗饱满鲜红，果肉细腻香甜，早餐酸奶、下午茶必备搭档。',29.90,1,'/uploads/草莓.png.avif','2025-12-23 15:01:17','2026-01-04 14:24:07'),(3,1,'阳光青提 500g','无籽阳光玫瑰青提，果肉爽脆多汁，入口清甜，冰镇后口感更佳。',24.90,1,'/uploads/青提.jpg.avif','2025-12-23 15:01:41','2026-01-04 14:24:00'),(4,1,'水晶葡萄 500g','皮薄肉厚的水晶葡萄，酸甜适口，适合作为日常餐后水果或儿童零食。',18.90,1,'/uploads/葡萄.jpg.avif','2025-12-23 15:02:03','2026-01-04 14:23:53'),(5,1,'新疆库尔勒香梨 2kg','来自新疆产区的香梨，果皮细薄，汁水丰富，冷藏后口感更加清爽细腻。\n',35.90,1,'/uploads/香梨.jpg.avif','2025-12-23 15:02:25','2026-01-04 14:23:45'),(6,2,'智利车厘子 500g J 级','智利进口车厘子，果粒均匀饱满，色泽深红，肉质紧实，甜度高，适合送礼与自用。',69.90,1,'/uploads/车厘子.jpg.avif','2025-12-23 15:02:50','2026-01-04 14:23:28'),(7,2,'新西兰金奇异果 6 颗装','金果品种奇异果，酸甜平衡，富含膳食纤维与维生素，轻食控热量的优选。',59.90,1,'/uploads/奇异果.jpg.avif','2025-12-23 15:03:11','2026-01-04 14:15:59'),(8,2,'澳洲无籽红提 1kg','澳洲进口无籽红提，果皮薄，甜度高，适合家庭聚会、下午茶拼盘水果。',49.90,1,'/uploads/无籽红提.png.avif','2025-12-23 15:03:49','2026-01-04 14:23:36'),(9,2,'美国蛇果 红富士 1.5kg','美国进口蛇果，果香浓郁，口感脆甜，适合直接食用或制作水果沙拉。',39.90,1,'/uploads/蛇果.jpg.avif','2025-12-23 15:04:10','2026-01-04 14:21:18'),(10,2,'秘鲁蓝莓 125g×2 盒','秘鲁原产小蓝莓，颗颗饱满，酸甜适中，可直接食用或搭配酸奶麦片享用。',45.90,1,'/uploads/蓝莓.jpg.avif','2025-12-23 15:04:44','2026-01-04 14:21:28'),(11,3,'赣南脐橙 家庭装 5kg','大包装赣南脐橙，适合家庭日常补充维C，果肉细嫩，汁多化渣。',69.90,1,'','2025-12-23 15:05:07','2025-12-23 15:05:07'),(12,3,'秭归纽荷尔脐橙 2.5kg','湖北秭归产地直发，甜度高，酸味柔和，果皮色泽金黄，水分充足。',42.90,1,'','2025-12-23 15:05:32','2025-12-23 15:05:32'),(13,3,'爱媛果冻橙 2kg 礼盒','果冻口感的爱媛橙，果肉柔软Q弹，汁水清甜，适合作为高档礼盒赠送。',59.90,1,'','2025-12-23 15:05:51','2025-12-23 15:05:51'),(14,3,'四川爱媛38号 柑橘 2.5kg','爆汁柑橘品种，轻轻一掰汁水横流，酸甜协调，儿童和老人都爱吃。',52.90,1,'','2025-12-23 15:06:07','2025-12-23 15:06:07'),(15,3,'蜜柚精选装 1 个约 1.8kg','福建平和蜜柚，果肉颗粒饱满，苦味低，适合冰镇后食用，夏日解腻之选。',29.90,1,'','2025-12-23 15:06:27','2025-12-23 15:06:27'),(16,4,'泰国金枕榴莲 1/4 果','泰国金枕品种榴莲，果肉绵密细腻，奶香浓郁，为你呈现独特的热带风味。',79.90,1,'','2025-12-23 15:06:44','2025-12-23 15:06:44'),(17,4,'海南贵妃芒 2kg','海南本地贵妃芒果，小果香气浓郁，纤维少，适合直接食用或制成果捞。',49.90,1,'','2025-12-23 15:07:00','2025-12-23 15:07:00'),(18,4,'越南红心火龙果 3 颗装','红心火龙果果肉细腻，甜度适中，颜色鲜艳，可用于果盘拼盘和冰沙。',35.90,1,'','2025-12-23 15:07:16','2025-12-23 15:07:16'),(19,4,'菲律宾香蕉 1.5kg','进口香蕉，香气浓郁，口感绵软，适合作为代餐或运动后简易补给。\n',19.90,1,'','2025-12-23 15:07:35','2025-12-23 15:07:35'),(20,4,'海南小台农芒果 2.5kg','小台农芒果香甜多汁，果核小，果肉多，适合全家分享或自制芒果牛奶。',56.90,1,'','2025-12-23 15:07:57','2025-12-23 15:07:57'),(21,5,'有机红富士苹果 2kg','通过有机认证的红富士苹果，种植过程少农残，果肉脆甜，适合全家日常食用。',49.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:08:13','2025-12-23 15:24:27'),(22,5,'有机黄瓜 500g','无蜡黄瓜，清脆多汁，适合作为凉拌菜或佐餐小食，口感清爽。',9.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:08:30','2025-12-23 15:24:21'),(23,5,'有机圣女果 500g','小番茄皮薄汁多，酸甜平衡，可直接当零食，搭配沙拉也十分合适。',16.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:08:49','2025-12-23 15:24:16'),(24,5,'有机生菜 300g','叶片嫩绿整齐，适合制作沙拉、三明治或烤肉包菜叶搭配食用。',12.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:09:06','2025-12-23 15:24:10'),(25,5,'有机胡萝卜 500g','颜色鲜亮，口感脆甜，可生吃、清炒或煲汤，补充膳食纤维和胡萝卜素。',10.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:09:23','2025-12-23 15:24:04'),(26,6,'缤纷果切拼盘（草莓/蓝莓/奇异果）','每日新鲜现切，包含草莓、蓝莓、奇异果等多种水果，适合两人分享的下午茶拼盘。',29.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:10:01','2025-12-23 15:23:58'),(27,6,'元气早餐果盒（苹果/香蕉/酸奶搭配）','轻食早餐组合，水果搭配酸奶，营养均衡，助你元气满满开启新一天。',24.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:10:16','2025-12-23 15:23:53'),(28,6,'轻负担沙拉果盒（生菜/圣女果/黄瓜）','低脂轻负担的蔬果沙拉盒，适合健身人群和晚餐替代，附简单沙拉酱包。',22.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:10:32','2025-12-23 15:23:47'),(29,6,'办公室下午茶果盒（橙子/葡萄/西瓜）','专为办公场景搭配的果切组合，清甜解腻，适合 2～3 人分享。',26.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:10:57','2025-12-23 15:23:41'),(30,6,'亲子分享果切大拼盘','多种当季水果混合果切，大份量装，适合家庭聚餐和朋友聚会时一起分享。',39.90,1,'/uploads/赣南脐橙.jpg.avif','2025-12-23 15:11:12','2026-01-04 10:52:52');
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_image`
--

DROP TABLE IF EXISTS `product_image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_image` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `url` varchar(2048) NOT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_product_image_product` (`product_id`),
  KEY `idx_product_image_sort` (`sort_order`),
  CONSTRAINT `fk_product_image_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=74 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_image`
--

LOCK TABLES `product_image` WRITE;
/*!40000 ALTER TABLE `product_image` DISABLE KEYS */;
INSERT INTO `product_image` VALUES (3,1,'/uploads/赣南脐橙.jpg.avif',1),(6,1,'/uploads/赣南脐橙2.jpg.avif',2),(25,11,'/uploads/赣南脐橙.jpg.avif',1),(26,11,'/uploads/赣南脐橙2.jpg.avif',2),(27,12,'/uploads/赣南脐橙.jpg.avif',1),(28,12,'/uploads/赣南脐橙2.jpg.avif',2),(29,13,'/uploads/赣南脐橙.jpg.avif',1),(30,13,'/uploads/赣南脐橙2.jpg.avif',2),(31,14,'/uploads/赣南脐橙.jpg.avif',1),(32,14,'/uploads/赣南脐橙2.jpg.avif',2),(33,15,'/uploads/赣南脐橙.jpg.avif',1),(34,15,'/uploads/赣南脐橙2.jpg.avif',2),(35,16,'/uploads/赣南脐橙.jpg.avif',1),(36,16,'/uploads/赣南脐橙2.jpg.avif',2),(37,17,'/uploads/赣南脐橙.jpg.avif',1),(38,17,'/uploads/赣南脐橙2.jpg.avif',2),(39,18,'/uploads/赣南脐橙.jpg.avif',1),(40,18,'/uploads/赣南脐橙2.jpg.avif',2),(41,19,'/uploads/赣南脐橙.jpg.avif',1),(42,19,'/uploads/赣南脐橙2.jpg.avif',2),(43,20,'/uploads/赣南脐橙.jpg.avif',1),(44,20,'/uploads/赣南脐橙2.jpg.avif',2),(45,21,'/uploads/赣南脐橙.jpg.avif',1),(46,21,'/uploads/赣南脐橙2.jpg.avif',2),(47,22,'/uploads/赣南脐橙.jpg.avif',1),(48,22,'/uploads/赣南脐橙2.jpg.avif',2),(49,23,'/uploads/赣南脐橙.jpg.avif',1),(50,23,'/uploads/赣南脐橙2.jpg.avif',2),(51,24,'/uploads/赣南脐橙.jpg.avif',1),(52,24,'/uploads/赣南脐橙2.jpg.avif',2),(53,25,'/uploads/赣南脐橙.jpg.avif',1),(54,25,'/uploads/赣南脐橙2.jpg.avif',2),(55,26,'/uploads/赣南脐橙.jpg.avif',1),(56,26,'/uploads/赣南脐橙2.jpg.avif',2),(57,27,'/uploads/赣南脐橙.jpg.avif',1),(58,27,'/uploads/赣南脐橙2.jpg.avif',2),(59,28,'/uploads/赣南脐橙.jpg.avif',1),(60,28,'/uploads/赣南脐橙2.jpg.avif',2),(61,29,'/uploads/赣南脐橙.jpg.avif',1),(62,29,'/uploads/赣南脐橙2.jpg.avif',2),(63,30,'/uploads/赣南脐橙.jpg.avif',1),(64,30,'/uploads/赣南脐橙2.jpg.avif',2),(65,7,'/uploads/奇异果.jpg.avif',0),(66,8,'/uploads/无籽红提.png.avif',0),(67,10,'/uploads/蓝莓.jpg.avif',0),(68,2,'/uploads/草莓.png.avif',0),(69,4,'/uploads/葡萄.jpg.avif',0),(70,9,'/uploads/蛇果.jpg.avif',0),(71,6,'/uploads/车厘子.jpg.avif',0),(72,3,'/uploads/青提.jpg.avif',0),(73,5,'/uploads/香梨.jpg.avif',0);
/*!40000 ALTER TABLE `product_image` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_sku`
--

DROP TABLE IF EXISTS `product_sku`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_sku` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sku_name` varchar(128) DEFAULT NULL,
  `attributes_json` json DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `stock` int NOT NULL DEFAULT '0',
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `sort_order` int NOT NULL DEFAULT '0',
  `version` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sku_product_name` (`product_id`,`sku_name`),
  KEY `idx_sku_product` (`product_id`),
  KEY `idx_sku_status` (`status`),
  CONSTRAINT `fk_sku_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_sku`
--

LOCK TABLES `product_sku` WRITE;
/*!40000 ALTER TABLE `product_sku` DISABLE KEYS */;
INSERT INTO `product_sku` VALUES (1,1,'家庭分享装 2.5kg',NULL,39.90,100,1,1,0),(2,1,'聚会大礼包 5kg',NULL,69.90,60,1,2,0),(3,2,'奶油草莓 500g 礼盒装',NULL,29.90,80,1,1,0),(4,2,'奶油草莓 1000g 礼盒装',NULL,54.90,50,1,2,0),(5,3,'阳光青提 500g 标准装',NULL,24.90,90,1,1,0),(6,3,'阳光青提 1000g 家庭装',NULL,46.90,60,1,2,0),(7,4,'水晶葡萄 500g 便携装',NULL,18.90,100,1,1,0),(8,4,'水晶葡萄 1000g 家庭装',NULL,34.90,70,1,2,0),(9,5,'香梨 2kg 精选装',NULL,35.90,80,1,1,0),(10,5,'香梨 4kg 礼盒装',NULL,64.90,50,1,2,0),(11,6,'车厘子 J 级 500g',NULL,69.90,60,1,1,0),(12,6,'车厘子 L 级 500g 精品装',NULL,89.90,40,1,2,0),(13,7,'金奇异果 6 颗礼盒装',NULL,49.90,70,1,1,0),(14,7,'金奇异果 10 颗家庭装',NULL,79.90,40,1,2,0),(15,8,'无籽红提 1000g 标准装',NULL,59.90,80,1,1,0),(16,8,'无籽红提 2000g 聚会装',NULL,109.90,50,1,2,0),(17,9,'蛇果 1.5kg 标准装',NULL,39.90,90,1,1,0),(18,9,'蛇果 3kg 家庭装',NULL,72.90,60,1,2,0),(19,10,'蓝莓 125g×2 小盒装',NULL,45.90,80,1,1,0),(20,10,'蓝莓 125g×4 分享装',NULL,82.90,50,1,2,0),(21,11,'赣南脐橙 5kg 家庭装',NULL,69.90,70,1,1,0),(22,11,'赣南脐橙 10kg 聚会装',NULL,129.90,40,1,2,0),(23,12,'纽荷尔脐橙 2.5kg 精选装',NULL,42.90,80,1,1,0),(24,12,'纽荷尔脐橙 5kg 家庭装',NULL,78.90,50,1,2,0),(25,13,'爱媛果冻橙 2kg 礼盒装',NULL,59.90,60,1,1,0),(26,13,'爱媛果冻橙 3kg 精品礼盒',NULL,84.90,40,1,2,0),(27,14,'爱媛38号 2.5kg 标准装',NULL,52.90,70,1,1,0),(28,14,'爱媛38号 5kg 大包装',NULL,96.90,45,1,2,0),(29,15,'蜜柚 1 个约 1.8kg 标准装',NULL,29.90,90,1,1,0),(30,15,'蜜柚 2 个装 家庭分享',NULL,54.90,60,1,2,0),(31,16,'金枕榴莲 1/4 果 标准件',NULL,79.90,40,1,1,0),(32,16,'金枕榴莲 半果 精选件',NULL,149.90,25,1,2,0),(33,17,'贵妃芒 2kg 标准装',NULL,49.90,80,1,1,0),(34,17,'贵妃芒 4kg 家庭装',NULL,89.90,50,1,2,0),(35,18,'红心火龙果 3 颗装',NULL,35.90,70,1,1,0),(36,18,'红心火龙果 6 颗家庭装',NULL,65.90,45,1,2,0),(37,19,'菲律宾香蕉 1.5kg 标准装',NULL,19.90,100,1,1,0),(38,19,'菲律宾香蕉 3kg 家庭装',NULL,34.90,70,1,2,0),(39,20,'小台农芒果 2.5kg 标准装',NULL,56.90,80,1,1,0),(40,20,'小台农芒果 5kg 大份装',NULL,99.90,50,1,2,0),(41,21,'有机红富士 2kg 标准装',NULL,49.90,70,1,1,0),(42,21,'有机红富士 4.5kg 家庭装',NULL,92.90,45,1,2,0),(43,22,'有机黄瓜 500g 标准装',NULL,9.90,120,1,1,0),(44,22,'有机黄瓜 1000g 家庭装',NULL,17.90,80,1,2,0),(45,23,'有机圣女果 500g 标准装',NULL,16.90,100,1,1,0),(46,23,'有机圣女果 1000g 家庭装',NULL,29.90,60,1,2,0),(47,24,'有机生菜 300g 标准装',NULL,12.90,90,1,1,0),(48,24,'有机生菜 600g 家庭装',NULL,22.90,60,1,2,0),(49,25,'有机胡萝卜 500g 标准装',NULL,10.90,100,1,1,0),(50,25,'有机胡萝卜 1000g 家庭装',NULL,19.90,70,1,2,0),(51,26,'缤纷果切拼盘 2 人份',NULL,29.90,60,1,1,0),(52,26,'缤纷果切拼盘 4 人份',NULL,49.90,40,1,2,0),(53,27,'元气早餐果盒 单人装',NULL,24.90,70,1,1,0),(54,27,'元气早餐果盒 双人装',NULL,39.90,45,1,2,0),(55,28,'轻负担沙拉果盒 标准份',NULL,22.90,80,1,1,0),(56,28,'轻负担沙拉果盒 大份装',NULL,35.90,50,1,2,0),(57,29,'下午茶果盒 2～3 人份',NULL,26.90,60,1,1,0),(58,29,'下午茶果盒 4～5 人份',NULL,46.90,40,1,2,0),(59,30,'亲子分享果切 3～4 人份',NULL,39.90,50,1,1,0),(60,30,'亲子分享果切 6 人份家庭装',NULL,69.90,30,1,2,0);
/*!40000 ALTER TABLE `product_sku` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `review`
--

DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `order_item_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `rating` tinyint NOT NULL,
  `content` text,
  `images_json` json DEFAULT NULL,
  `status` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_once` (`order_item_id`,`user_id`),
  KEY `fk_review_user` (`user_id`),
  KEY `idx_review_product` (`product_id`),
  KEY `idx_review_status` (`status`),
  CONSTRAINT `fk_review_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_item` (`id`),
  CONSTRAINT `fk_review_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `review`
--

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (1,1,1,1,5,'好吃😋',NULL,0,'2025-12-23 15:25:50','2025-12-26 13:22:39'),(2,1,4,1,5,'好吃。',NULL,0,'2026-01-04 09:47:19','2026-01-04 10:55:14');
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_address`
--

DROP TABLE IF EXISTS `user_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `receiver` varchar(64) NOT NULL,
  `phone` varchar(32) NOT NULL,
  `province` varchar(64) DEFAULT NULL,
  `city` varchar(64) DEFAULT NULL,
  `district` varchar(64) DEFAULT NULL,
  `detail` varchar(255) NOT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_address_user` (`user_id`),
  KEY `idx_address_default` (`user_id`,`is_default`),
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_address`
--

LOCK TABLES `user_address` WRITE;
/*!40000 ALTER TABLE `user_address` DISABLE KEYS */;
INSERT INTO `user_address` VALUES (1,1,'张三','123456789','浙江省','杭州市','滨江区','立业园',0,'2025-12-22 13:40:28','2025-12-26 12:20:56'),(3,1,'王五','12345566','浙江省','杭州市','滨江区','立德园',0,'2026-01-04 09:49:17','2026-01-04 09:49:17');
/*!40000 ALTER TABLE `user_address` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-04 14:42:53
