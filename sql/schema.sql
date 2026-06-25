CREATE DATABASE IF NOT EXISTS ai_qa_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_qa_system;

DROP TABLE IF EXISTS ai_qa_record;
DROP TABLE IF EXISTS ai_document;
DROP TABLE IF EXISTS ai_user;

CREATE TABLE ai_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(64) NOT NULL,
    password VARCHAR(128) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE ai_document (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    tags VARCHAR(200),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_user_id (user_id),
    FULLTEXT KEY ft_title_content (title, content),
    CONSTRAINT fk_document_user FOREIGN KEY (user_id) REFERENCES ai_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识文档表';

CREATE TABLE ai_qa_record (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question VARCHAR(1000) NOT NULL,
    answer TEXT NOT NULL,
    agent_trace VARCHAR(1000),
    source_documents TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time),
    CONSTRAINT fk_qa_user FOREIGN KEY (user_id) REFERENCES ai_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问答历史表';

INSERT INTO ai_user (id, username, password, nickname, status)
VALUES (1001, 'demo', '123456', '演示用户', 1);

INSERT INTO ai_document (id, user_id, title, content, tags)
VALUES
    (2001, 1001, '项目架构说明', '本项目由 Spring Boot 和 Python LangChain 两个服务组成。Spring Boot 管理用户、知识文档和问答记录，Python LangChain 负责 Agent、Prompt、Tool Calling 和知识库问答。', '架构,Spring Boot,LangChain'),
    (2002, 1001, 'Agent 工具调用流程', '用户从 Spring Boot 页面提问后，Spring Boot 调用 Python /agent/ask。Python Agent 先通过 search_documents 工具调用 Spring Boot 内部文档检索接口，再通过 save_qa_history 工具调用 Spring Boot 保存问答历史。', 'Agent,Tool Calling'),
    (2003, 1001, '简历亮点', '该项目可以展示 Java 后端业务接口设计、Python AI 服务拆分、LangChain Prompt 编排、工具调用、跨服务 HTTP 调用、知识库问答和问答历史落库。', '简历,AI应用');
