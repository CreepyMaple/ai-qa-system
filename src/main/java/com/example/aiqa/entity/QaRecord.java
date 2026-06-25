package com.example.aiqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("ai_qa_record")
@EqualsAndHashCode(callSuper = true)
public class QaRecord extends BaseEntity {
    private Long id;
    private Long userId;
    private String question;
    private String answer;
    private String agentTrace;
    private String sourceDocuments;
}
