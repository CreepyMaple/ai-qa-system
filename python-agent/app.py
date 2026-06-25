from __future__ import annotations

import json
from typing import Any

import requests
import uvicorn
from fastapi import FastAPI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.tools import tool
from pydantic import BaseModel, Field

SPRING_BOOT_BASE_URL = "http://localhost:8081"

app = FastAPI(title="Python LangChain Agent Service", version="1.0.0")


class AskRequest(BaseModel):
    userId: int = Field(..., description="Spring Boot user id")
    question: str = Field(..., description="User question")


class AskResponse(BaseModel):
    answer: str
    trace: str
    sources: list[str]
    savedRecordId: int | None = None


@tool
def search_documents(user_id: int, keyword: str) -> list[dict[str, Any]]:
    """Search knowledge documents from Spring Boot by user id and keyword."""
    response = requests.get(
        f"{SPRING_BOOT_BASE_URL}/internal/documents/search",
        params={"userId": user_id, "keyword": keyword},
        timeout=8,
    )
    response.raise_for_status()
    body = response.json()
    if body.get("code") != 200:
        raise RuntimeError(body.get("message", "Spring Boot document search failed"))
    return body.get("data") or []


@tool
def save_qa_history(
    user_id: int,
    question: str,
    answer: str,
    agent_trace: str,
    source_documents: str,
) -> int:
    """Save QA history to Spring Boot after the agent finishes answering."""
    response = requests.post(
        f"{SPRING_BOOT_BASE_URL}/internal/qa-records",
        json={
            "userId": user_id,
            "question": question,
            "answer": answer,
            "agentTrace": agent_trace,
            "sourceDocuments": source_documents,
        },
        timeout=8,
    )
    response.raise_for_status()
    body = response.json()
    if body.get("code") != 200:
        raise RuntimeError(body.get("message", "Spring Boot QA history save failed"))
    return int(body.get("data"))


class KnowledgeQaAgent:
    """A local deterministic LangChain-style agent for offline demos."""

    def __init__(self) -> None:
        self.prompt = ChatPromptTemplate.from_messages(
            [
                (
                    "system",
                    "你是企业知识库问答 Agent。你必须先调用文档检索工具，再基于检索结果回答，最后调用保存历史工具。",
                ),
                (
                    "human",
                    "用户ID：{user_id}\n问题：{question}\n检索到的文档：{documents}",
                ),
            ]
        )
        self.tools = {
            "search_documents": search_documents,
            "save_qa_history": save_qa_history,
        }

    def run(self, user_id: int, question: str) -> AskResponse:
        keyword = self._extract_keyword(question)
        trace_steps: list[str] = []

        trace_steps.append(f"Tool Calling: search_documents(user_id={user_id}, keyword='{keyword}')")
        documents = self.tools["search_documents"].invoke({"user_id": user_id, "keyword": keyword})

        prompt_value = self.prompt.invoke(
            {
                "user_id": user_id,
                "question": question,
                "documents": json.dumps(documents, ensure_ascii=False),
            }
        )
        answer = self._compose_answer(question, documents, prompt_value.to_string())
        sources = [doc.get("title", "") for doc in documents]
        source_documents = json.dumps(
            [{"id": doc.get("id"), "title": doc.get("title")} for doc in documents],
            ensure_ascii=False,
        )

        trace = " -> ".join(trace_steps + ["Prompt Rendering", "Answer Generation"])
        trace_steps.append("Tool Calling: save_qa_history(...)")
        saved_record_id = self.tools["save_qa_history"].invoke(
            {
                "user_id": user_id,
                "question": question,
                "answer": answer,
                "agent_trace": " -> ".join(trace_steps),
                "source_documents": source_documents,
            }
        )

        return AskResponse(
            answer=answer,
            trace=" -> ".join(trace_steps),
            sources=sources,
            savedRecordId=saved_record_id,
        )

    def _extract_keyword(self, question: str) -> str:
        for word in ["Agent", "工具", "Tool", "Spring Boot", "LangChain", "简历", "项目", "知识库"]:
            if word.lower() in question.lower():
                return word
        return question[:20]

    def _compose_answer(self, question: str, documents: list[dict[str, Any]], rendered_prompt: str) -> str:
        if not documents:
            return (
                "暂未从知识库检索到相关文档。你可以先在页面左侧新增文档，再重新提问。"
                f"\n\n本次问题：{question}"
            )

        snippets = []
        for index, doc in enumerate(documents, start=1):
            content = str(doc.get("content", "")).strip()
            snippets.append(f"{index}. 《{doc.get('title')}》：{content[:220]}")

        return (
            "根据知识库检索结果，可以这样回答：\n\n"
            + "\n".join(snippets)
            + "\n\n项目亮点：Spring Boot 管理业务数据和接口，Python LangChain Agent 负责 Prompt 编排与 Tool Calling；"
            "Agent 先调用文档检索工具，再调用问答历史保存工具，形成完整的 AI 应用闭环。"
            f"\n\nPrompt 已渲染并参与推理，长度：{len(rendered_prompt)} 字符。"
        )


agent = KnowledgeQaAgent()


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}


@app.post("/agent/ask", response_model=AskResponse)
def ask(request: AskRequest) -> AskResponse:
    return agent.run(request.userId, request.question)


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
