
### 1. 用户表 (`user`)

CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `avatar` VARCHAR(255) NULL COMMENT '头像URL',
  `role` VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色 (例如: ROLE_USER, ROLE_ADMIN)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_username` (`username`),
  UNIQUE INDEX `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


### 2. 分类表 (`category`)




CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(255) NULL COMMENT '分类描述',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';


### 3. 文章表 (`post`)


CREATE TABLE `post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `user_id` BIGINT NOT NULL COMMENT '作者ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `title` VARCHAR(255) NOT NULL COMMENT '文章标题',
  `content_md` MEDIUMTEXT NOT NULL COMMENT 'Markdown格式原文',
  `content_html` MEDIUMTEXT NOT NULL COMMENT 'HTML格式内容',
  `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态 (PUBLISHED: 已发布, DRAFT: 草稿)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_category_id` (`category_id`),
  CONSTRAINT `fk_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_post_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';


### 4. 标签表 (`tag`)


CREATE TABLE `tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';


### 5. 文章-标签关联表 (`post_tag`)


CREATE TABLE `post_tag` (
  `post_id` BIGINT NOT NULL COMMENT '文章ID',
  `tag_id` BIGINT NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`post_id`, `tag_id`),
  CONSTRAINT `fk_post_tag_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_post_tag_tag` FOREIGN KEY (`tag_id`) REFERENCES `tag` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章与标签关联表';


### 6. 评论表 (`comment`)
CREATE TABLE `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` BIGINT NOT NULL COMMENT '文章ID',
  `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `parent_id` BIGINT NULL COMMENT '父评论ID (用于二级评论)',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_post_id` (`post_id`),
  INDEX `idx_user_id` (`user_id`),
  CONSTRAINT `fk_comment_post` FOREIGN KEY (`post_id`) REFERENCES `post` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';
use sk530_backend;
CREATE TABLE `announcement` (
                                `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
                                `title` VARCHAR(255) NOT NULL COMMENT '通知标题',
                                `content` MEDIUMTEXT NOT NULL COMMENT '通知内容',
                                `type` VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '通知类型 (NORMAL: 普通, URGENT: 紧急, IMPORTANT: 重要)',
                                `status` VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态 (PUBLISHED: 已发布, DRAFT: 草稿)',
                                `publish_time` DATETIME NULL COMMENT '发布时间',
                                `expire_time` DATETIME NULL COMMENT '过期时间',
                                `sticky` BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否置顶',
                                `created_by` BIGINT NOT NULL COMMENT '创建者ID',
                                `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (`id`),
                                INDEX `idx_created_by` (`created_by`),
                                INDEX `idx_publish_time` (`publish_time`),
                                INDEX `idx_status` (`status`),
                                CONSTRAINT `fk_announcement_user` FOREIGN KEY (`created_by`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

CREATE TABLE `announcement_attachment` (
                                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '附件ID',
                                           `announcement_id` BIGINT NOT NULL COMMENT '通知ID',
                                           `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
                                           `file_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
                                           `file_size` BIGINT NOT NULL COMMENT '文件大小(字节)',
                                           `file_type` VARCHAR(100) NOT NULL COMMENT '文件类型',
                                           `download_count` INT NOT NULL DEFAULT 0 COMMENT '下载次数',
                                           `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                           PRIMARY KEY (`id`),
                                           INDEX `idx_announcement_id` (`announcement_id`),
                                           CONSTRAINT `fk_attachment_announcement` FOREIGN KEY (`announcement_id`) REFERENCES `announcement` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知附件表';