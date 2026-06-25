package com.example.aiqa.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QaRecordVO {
    private Long id;
    private Long userId;
    private String question;
    private String answer;
    private String agentTrace;
    private String sourceDocuments;
    private LocalDateTime createTime;
}
