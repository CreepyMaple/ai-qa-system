package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import com.example.aiqa.dto.AgentAskResponse;
import com.example.aiqa.dto.AskRequest;
import com.example.aiqa.service.ChatService;
import com.example.aiqa.service.QaRecordService;
import com.example.aiqa.vo.QaRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@Tag(name = "智能问答")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final QaRecordService qaRecordService;

    public ChatController(ChatService chatService, QaRecordService qaRecordService) {
        this.chatService = chatService;
        this.qaRecordService = qaRecordService;
    }

    @Operation(summary = "向 Python LangChain Agent 提问")
    @PostMapping("/ask")
    public Result<AgentAskResponse> ask(@Valid @RequestBody AskRequest request) {
        return Result.ok(chatService.ask(request));
    }

    @Operation(summary = "问答历史")
    @GetMapping("/history")
    public Result<List<QaRecordVO>> history(@RequestParam @NotNull Long userId) {
        return Result.ok(qaRecordService.history(userId));
    }
}
