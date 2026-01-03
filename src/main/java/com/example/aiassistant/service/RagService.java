package com.example.aiassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author:86134
 * @Date:2026/1/2
 * @Description:
 **/
@Service
public class RagService {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    // 构造函数注入，推荐方式
    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    /**
     * 第一步：知识入库
     * 模拟将企业文档写入向量数据库
     */
    public String initKnowledge() {
        // 模拟一些私有数据，实际上可以从 PDF/Word 读取
        String enterpriseData = """
                企业内部报销规定：
                1. 只有周五可以提交报销申请。
                2. 出差餐补标准为每天 200 元。
                3. 打车发票必须由滴滴出行开具。
                4. 任何超过 5000 元的报销都需要 CEO 审批。
                """;

        // 创建文档对象
        List<Document> documents = List.of(
                new Document(enterpriseData)
        );

        // 存入向量数据库（自动分片 + 计算 Embedding）
        vectorStore.add(documents);

        return "知识库初始化完成！";
    }

    /**
     * 第二步：RAG 对话
     */
    public String ask(String question) {
        System.out.println("1. 收到提问: " + question);

        // 1. 检索
        List<Document> similarDocs = vectorStore.similaritySearch(
                SearchRequest.query(question).withTopK(2)
        );
        System.out.println("2. 检索到的文档数量: " + similarDocs.size());

        // 2. 拼接上下文
        String context = similarDocs.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n"));
        System.out.println("3. 构建的上下文: " + context);

        // 3. 构建 Prompt
        String promptText = """
                你是一个专业的企业财务助手。请仅根据下方的【上下文信息】回答用户问题。
                如果上下文中没有答案，请直接说“我不知道”，严禁编造信息。
                
                【上下文信息】：
                {context}
                
                【用户问题】：
                {question}
                """;

        // 4. 调用 AI
        System.out.println("4. 正在请求通义千问...");
        String response = chatClient.prompt()
                .user(u -> u.text(promptText)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();

        System.out.println("5. AI回复成功: " + response);
        return response;
    }
}
