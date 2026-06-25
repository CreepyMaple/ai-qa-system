package com.example.aiqa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InternalQaSaveRequest {
    @NotNull
    private Long userId;

    @NotBlank
    private String question;

    @NotBlank
    private String answer;

    private String agentTrace;
    private String sourceDocuments;
}
