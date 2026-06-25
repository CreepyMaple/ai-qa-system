package com.example.aiqa.dto;

import lombok.Data;

import java.util.List;

@Data
public class AgentAskResponse {
    private String answer;
    private String trace;
    private List<String> sources;
    private Long savedRecordId;
}
