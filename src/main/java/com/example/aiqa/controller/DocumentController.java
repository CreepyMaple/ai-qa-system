package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import com.example.aiqa.dto.DocumentSaveRequest;
import com.example.aiqa.service.DocumentService;
import com.example.aiqa.vo.DocumentVO;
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
@Tag(name = "文档管理")
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @Operation(summary = "新增知识文档")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody DocumentSaveRequest request) {
        return Result.ok(documentService.create(request));
    }

    @Operation(summary = "文档列表")
    @GetMapping
    public Result<List<DocumentVO>> list(@RequestParam @NotNull Long userId) {
        return Result.ok(documentService.list(userId));
    }
}
