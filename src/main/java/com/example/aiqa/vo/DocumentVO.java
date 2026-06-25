package com.example.aiqa.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentVO {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String tags;
    private LocalDateTime createTime;
}
