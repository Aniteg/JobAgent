/*
SQLyog Ultimate v12.09 (64 bit)
MySQL - 5.7.44-log : Database - aijob
*********************************************************************
*/


/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`aijob` /*!40100 DEFAULT CHARACTER SET utf8mb4 */;

USE `aijob`;

/*Table structure for table `ai_resume_job` */

DROP TABLE IF EXISTS `ai_resume_job`;

CREATE TABLE `ai_resume_job` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_title` text COLLATE utf8mb4_unicode_ci COMMENT '岗位名称',
  `salary_range` text COLLATE utf8mb4_unicode_ci COMMENT '薪资范围',
  `work_location` text COLLATE utf8mb4_unicode_ci COMMENT '地点',
  `required_experience` text COLLATE utf8mb4_unicode_ci COMMENT '经验',
  `education_requirement` text COLLATE utf8mb4_unicode_ci COMMENT '学历',
  `job_description` mediumtext COLLATE utf8mb4_unicode_ci COMMENT '岗位描述',
  `company_name` text COLLATE utf8mb4_unicode_ci COMMENT '公司名称',
  `recruiter_contact` text COLLATE utf8mb4_unicode_ci COMMENT '岗位HR',
  `rpid` text COLLATE utf8mb4_unicode_ci COMMENT '投递批次',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Table structure for table `ai_resume_report` */

DROP TABLE IF EXISTS `ai_resume_report`;

CREATE TABLE `ai_resume_report` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `rpid` varchar(255) DEFAULT NULL,
  `report` text,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
