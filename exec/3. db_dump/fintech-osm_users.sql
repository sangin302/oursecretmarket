-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: j13a306.p.ssafy.io    Database: fintech-osm
-- ------------------------------------------------------
-- Server version	8.0.43-0ubuntu0.22.04.1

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
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '회원 아이디',
  `uuid` binary(16) NOT NULL COMMENT 'UUID(외부 통신용)',
  `name` varchar(50) NOT NULL COMMENT '이름',
  `email` varchar(100) NOT NULL COMMENT '이메일',
  `nickname` varchar(30) NOT NULL COMMENT '닉네임',
  `password` varchar(64) DEFAULT NULL COMMENT '비밀번호 (SHA-계열 또는 해시 저장)',
  `grade` tinyint NOT NULL COMMENT '학년(1,2,3 등)',
  `class` varchar(10) NOT NULL COMMENT '반 또는 클래스 이름',
  `image_url` varchar(255) DEFAULT NULL COMMENT '프로필 이미지 URL',
  `ssal` int NOT NULL COMMENT '현재 쌀(ssal)',
  `accumulated_ssal` int NOT NULL COMMENT '누적 쌀',
  `accumulated_tax` int NOT NULL COMMENT '누적 세금',
  `monthly_quiz_income` int NOT NULL COMMENT '월별 퀴즈 소득',
  `tax_bracket` enum('BRACKET_1','BRACKET_2','BRACKET_3','BRACKET_4') NOT NULL COMMENT '소득세 구간',
  `provider` enum('LOCAL','KAKAO') DEFAULT NULL COMMENT '가입 공급자 (LOCAL, KAKAO)',
  `provider_id` varchar(255) DEFAULT NULL COMMENT '공급자 식별자 (소셜 로그인용)',
  `deleted_at` datetime DEFAULT NULL COMMENT '삭제 일시 (soft delete)',
  `bool_blocked` tinyint(1) NOT NULL COMMENT '정지 여부',
  `block_started_at` datetime DEFAULT NULL COMMENT '정지 시작 일시',
  `block_expired_at` datetime DEFAULT NULL COMMENT '정지 만료 일시',
  `quiz_streak` smallint NOT NULL COMMENT '퀴즈 연속 푼 일수',
  `bool_active` tinyint(1) NOT NULL COMMENT '활성 여부 (soft delete용)',
  `school_id` smallint DEFAULT NULL COMMENT '소속 학교 아이디',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성 일시',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정 일시',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uuid` (`uuid`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `nickname` (`nickname`),
  KEY `fk_users_schools` (`school_id`),
  CONSTRAINT `fk_users_schools` FOREIGN KEY (`school_id`) REFERENCES `schools` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,_binary '\�\"D\�O�FҾ?E\�\"]�\�','김건학','kkh10002@naver.com','고낙이','$2a$10$RrtgGUTzQgKKvxmEa/lGkuIJWxqFmtoZ4R3wikH5Cb7JtZBBzCu6S',1,'4','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758855380250-user-profile.jpg',368900,491500,15300,255000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 11:56:21','2025-09-29 00:33:04'),(2,_binary 'O��B\�H��;�(���A','신정운','uni@example.com','우니','$2a$10$4K14dK8t3fSVs53.T8lQouRQI/7c7Emn5GyryA9h6k9kJKfs0/ggO',3,'2','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758856653636-user-profile.png',20500,24400,1500,25000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 12:17:34','2025-09-28 04:13:08'),(3,_binary '\�˥-Gǹ\Z.\�~��','송명철','msoko1@naver.com','공수백','$2a$10$wOiBcGHxb1t8cDwAInGH0uN4Fyp4R5QHmX3Dco1WyfOgN6.5w1I7a',1,'25','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758860816853-kakao-profile.jpg',10618950,491000,30900,485000,'BRACKET_2','KAKAO','4458315183',NULL,0,NULL,NULL,1,1,1,'2025-09-26 13:27:25','2025-09-28 23:50:12'),(4,_binary '\�9�nA���JO\�\�','함영은','ye@example.com','영이','$2a$10$rUccWjN6PZy2DJWQD9G99uNXidCfEZfnrVQVCOCNHxMTbv1EQ6aqi',1,'1','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758866465978-user-profile.jpg',79000,141000,9000,150000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 15:01:05','2025-09-29 01:04:12'),(5,_binary '�e\�� ]Dj����+�','테스트','asdasd@asd.com','테스트계정','$2a$10$WalUjK0nh9DQBjNv1cuwi.HTtAuRURx1XZKkf1DvhrcZeDUeJAcbS',1,'2','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758866817762-user-profile.png',18900,23500,1500,25000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 15:06:59','2025-09-27 12:49:37'),(6,_binary 'X$�BCU��\�C���6','김건락','gonagi@naver.com','숭이','$2a$10$8X/suFpu7oIUAlUdhXg3suMGnMeVLxEqDfjMQp0NnSCAhjZ34WI.e',3,'4','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758867779131-user-profile.jpeg',479560,338500,16500,275000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 15:23:04','2025-09-28 23:49:04'),(8,_binary '�`�&A�����x\�','이석규','01040307@naver.com','고니이','$2a$10$vGh2ZR1Ei/wjZAoAmFANaeTOTsX/WxjdFMby400bzvQ2iHfMU27qi',1,'2','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758878176628-user-profile.png',9982200,10832200,1200,20000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 18:16:17','2025-09-28 23:58:35'),(9,_binary 'ߟ\"�{F��f\�\�=\�0','최상인','tkddls0127@naver.com','god','$2a$10$uoSBsx9..uxHizRk1anLD.3c70Wb22fC8q1466HfmUC2411aK6XKy',1,'2','',1036400,56400,3600,60000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-26 23:30:06','2025-09-28 23:50:37'),(10,_binary 'ɔ\�XDM+�W�%\�\�4�','강컨','mstkang@naver.com','강컨','$2a$10$4riTKQdW3q.mOj1L/DcN3uGNcw.wqO29AR96hUXX4IG7NtWhmm9bK',1,'2','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1758944502498-user-profile.ico',4100,4000,0,0,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,0,1,1,'2025-09-27 12:41:43','2025-09-27 12:49:37'),(11,_binary '\�\�7�o7Gȑr	�;\�S)','하이디라오','jkhg@naver.com','fancy','$2a$10$W9dB4DbUui5qzb/PqOx7k.1qsXGpkGUjd1YjazsTXwYg2vdWJPN8m',2,'10','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1759033267697-user-profile.png',23500,23500,1500,25000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,1,1,1,'2025-09-28 13:21:09','2025-09-28 13:22:46'),(12,_binary '\��>1FxLҨ���\�d�','기기','11@naver.com','한글','$2a$10$pYa3.tx6UUnaBn42PJwUe.fKuyd0ElJ/IH4NPdQUEy2jVL4hZxrdq',1,'1','',23500,23500,1500,25000,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,2,1,1671,'2025-09-28 16:32:15','2025-09-29 00:32:35'),(13,_binary '�\�\�ޖ�D.���\r���','김민지','minji@naver.com','민지','$2a$10$QRKWnMNiLe4pQssUb8ZDyeA3fEAkx9bFSzUo8LGuvfQpM8TVAvYMq',2,'10','https://fintech-osm-files.s3.ap-northeast-2.amazonaws.com/profile%2F1759066794995-user-profile.png',0,0,0,0,'BRACKET_1','LOCAL',NULL,NULL,0,NULL,NULL,0,1,1,'2025-09-28 22:39:56','2025-09-28 22:39:56'),(14,_binary '>\�V�\'\�K0���\�e\�>\�','일일일','111@naver.com','일일일','$2a$10$Vb6PkpZGakuFhl40/XfPh.8svgcHwCzj0mlq3fu0HMBzzN7DqB3Au',1,'1','',545000,545000,505000,550000,'BRACKET_2','LOCAL',NULL,NULL,0,NULL,NULL,1,1,2206,'2025-09-28 23:52:31','2025-09-28 23:55:49');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-09-29  1:24:25
