package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import com.example.aiqa.dto.InternalQaSaveRequest;
import com.example.aiqa.service.DocumentService;
import com.example.aiqa.service.QaRecordService;
import com.example.aiqa.vo.DocumentVO;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Hidden
@Validated
@RestController
@RequestMapping("/internal")
public class InternalController {

    private final DocumentService documentService;
    private final QaRecordService qaRecordService;

    public InternalController(DocumentService documentService, QaRecordService qaRecordService) {
        this.documentService = documentService;
        this.qaRecordService = qaRecordService;
    }

    @GetMapping("/documents/search")
    public Result<List<DocumentVO>> searchDocuments(@RequestParam @NotNull Long userId,
                                                    @RequestParam @NotBlank String keyword) {
        return Result.ok(documentService.search(userId, keyword));
    }

    @PostMapping("/qa-records")
    public Result<Long> saveQaRecord(@Valid @RequestBody InternalQaSaveRequest request) {
        return Result.ok(qaRecordService.save(request));
    }
}
