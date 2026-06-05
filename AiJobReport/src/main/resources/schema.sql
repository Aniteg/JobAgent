-- AiJobReport Database Schema
-- Author: An_itgeg
-- License: MIT

-- 创建数据库（如果需要）
-- CREATE DATABASE IF NOT EXISTS aijob DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE aijob;

-- 简历报告表
CREATE TABLE IF NOT EXISTS `ai_resume_report` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rpid` varchar(64) DEFAULT NULL COMMENT '报告唯一标识',
  `report` text COMMENT '报告内容',
  `create_time` varchar(50) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_rpid` (`rpid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI简历报告表';