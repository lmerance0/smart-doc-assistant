package com.example.aiassistant.controller;

import com.example.aiassistant.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author:86134
 * @Date:2026/1/2
 * @Description:
 **/
@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatClient chatClient;
    private final RagService ragService;

    // 1. 普通聊天接口（测试用）
    @GetMapping("/chat")
    public String simpleChat(@RequestParam String msg) {
        return chatClient.prompt()
                .user(msg)
                .call()
                .content();
    }

    // 2. 初始化知识库接口
    @GetMapping("/load")
    public String load() {
        return ragService.initKnowledge();
    }

    // 3. RAG 智能问答接口
    @GetMapping("/ask")
    public String ask(@RequestParam String question) {
        return ragService.ask(question);
    }
}
