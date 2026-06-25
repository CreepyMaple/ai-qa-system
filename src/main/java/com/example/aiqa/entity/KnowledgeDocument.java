package com.example.aiqa.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("ai_document")
@EqualsAndHashCode(callSuper = true)
public class KnowledgeDocument extends BaseEntity {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String tags;
}
