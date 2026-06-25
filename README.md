# Spring Boot + Python LangChain 智能问答系统

一个用于 Java 后端实习简历展示的 AI 应用项目。Spring Boot 负责用户、文档、问答记录和业务接口管理；Python LangChain 负责 Agent、Prompt、Tool Calling 和知识库问答。

## 架构

- Spring Boot 服务：`http://localhost:8081`
- Python LangChain 服务：`http://localhost:8000`
- MySQL 数据库：`ai_qa_system`

调用链路：

1. 用户在 Spring Boot 页面提问。
2. Spring Boot 调用 Python `/agent/ask`。
3. Python Agent 使用 LangChain Prompt 组织任务。
4. Agent 调用 `search_documents` Tool，请求 Spring Boot `/internal/documents/search`。
5. Agent 生成答案后调用 `save_qa_history` Tool，请求 Spring Boot `/internal/qa-records` 保存历史。
6. Spring Boot 页面展示答案和问答历史。

## 技术栈

- Java 17、Spring Boot 3、MyBatis-Plus、MySQL、Knife4j
- Python 3、FastAPI、Uvicorn、LangChain Core、Requests

## 启动

先导入数据库：

```bash
D:\soft\mysql-8.4.10-winx64\bin\mysql.exe -uroot -proot < sql\schema.sql
```

启动 Spring Boot：

```bash
mvn spring-boot:run
```

启动 Python LangChain：

```bash
python -m venv D:\soft\aiqa-venv
D:\soft\aiqa-venv\Scripts\pip.exe install -r python-agent\requirements.txt
D:\soft\aiqa-venv\Scripts\python.exe python-agent\app.py
```

打开页面：

```text
http://localhost:8081/
```

测试账号：

```text
demo / 123456
```

本机已安装的运行环境：

- MySQL：`D:\soft\mysql-8.4.10-winx64`
- Python 虚拟环境：`D:\soft\aiqa-venv`

一键启动脚本：

```powershell
.\start-all.ps1
```

## 简历描述

Spring Boot + Python LangChain 智能问答系统：基于 Spring Boot 设计用户、知识文档、问答历史等业务接口和数据表，使用 MyBatis-Plus 完成数据持久化；基于 Python FastAPI + LangChain 实现 Agent、Prompt 编排和 Tool Calling，Agent 可调用 Spring Boot 文档检索接口完成知识库问答，并调用历史保存接口实现问答记录落库；通过前端演示页面完成文档维护、智能提问、答案展示和历史查询，体现 Java 后端与 AI 服务解耦、跨服务 HTTP 调用和 AI 应用工程化能力。
