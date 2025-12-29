-- 建数据库
CREATE DATABASE IF NOT EXISTS food_online CHARACTER SET utf8mb4;

-- 使用数据库
USE food_online;

-- Spring AI Chat Memory 表（必需）
CREATE TABLE IF NOT EXISTS SPRING_AI_CHAT_MEMORY (
                                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                                     conversation_id VARCHAR(255) NOT NULL,
                                                     content TEXT NOT NULL,
                                                     type VARCHAR(50) NOT NULL,
                                                     timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                                     PRIMARY KEY (id),
                                                     INDEX idx_conversation_id (conversation_id),
                                                     INDEX idx_timestamp (timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Spring AI 聊天记忆表';

-- 您的业务表
CREATE TABLE IF NOT EXISTS d_chat_type_history (
                                                   id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键id',
                                                   type INT NOT NULL COMMENT '会话类型，详见ChatType枚举',
                                                   chat_id VARCHAR(225) NOT NULL COMMENT '会话id',
                                                   title VARCHAR(512) DEFAULT NULL COMMENT '标题',
                                                   create_time DATETIME DEFAULT NULL COMMENT '创建时间',
                                                   edit_time DATETIME DEFAULT NULL COMMENT '编辑时间',
                                                   status TINYINT(1) DEFAULT 1 COMMENT '1:正常 0:删除',
                                                   PRIMARY KEY (id),
                                                   INDEX idx_chat_id (chat_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='会话历史表';