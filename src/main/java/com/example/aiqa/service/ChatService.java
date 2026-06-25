package com.example.aiqa.service;

import com.example.aiqa.dto.AgentAskRequest;
import com.example.aiqa.dto.AgentAskResponse;
import com.example.aiqa.dto.AskRequest;
import com.example.aiqa.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class ChatService {

    private final RestTemplate restTemplate;
    private final UserService userService;
    private final String langchainBaseUrl;

    public ChatService(RestTemplate restTemplate,
                       UserService userService,
                       @Value("${langchain.base-url}") String langchainBaseUrl) {
        this.restTemplate = restTemplate;
        this.userService = userService;
        this.langchainBaseUrl = langchainBaseUrl;
    }

    public AgentAskResponse ask(AskRequest request) {
        userService.requireUser(request.getUserId());
        try {
            AgentAskResponse response = restTemplate.postForObject(
                    langchainBaseUrl + "/agent/ask",
                    new AgentAskRequest(request.getUserId(), request.getQuestion()),
                    AgentAskResponse.class
            );
            if (response == null) {
                throw new BusinessException("Python LangChain 服务无响应");
            }
            return response;
        } catch (RestClientException ex) {
            throw new BusinessException(503, "Python LangChain 服务调用失败：" + ex.getMessage());
        }
    }
}
