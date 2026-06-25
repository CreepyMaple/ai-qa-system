package com.example.aiqa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AgentAskRequest {
    private Long userId;
    private String question;
}
