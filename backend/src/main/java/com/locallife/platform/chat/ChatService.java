package com.locallife.platform.chat;

import com.locallife.platform.common.ApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("${spring.ai.openai.api-key:}")
    private String openAiApiKey;

    public ChatResult complete(String userMessage) {
        if (!StringUtils.hasText(openAiApiKey)) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "未配置 Spring AI API Key（请设置环境变量 SPRING_AI_OPENAI_API_KEY）");
        }

        List<Document> docs;
        try {
            docs = vectorStore.similaritySearch(
                    SearchRequest.query(userMessage).withTopK(5)
            );
        } catch (Exception e) {
            log.warn("知识库向量检索失败（常见：Embedding 额度/密钥、PgVector 不可达），将不使用检索上下文: {}", shortMessage(e));
            docs = List.of();
        }

        Set<String> unique = docs.stream()
                .map(Document::getText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        String context = String.join("\n---\n", unique);

        String system = "你是本地生活平台客服。仅根据「知识片段」回答用户；若片段不足以回答，请说明并建议联系人工客服。不要编造优惠或政策。";
        String userContent = context.isBlank()
                ? userMessage
                : "知识片段：\n" + context + "\n\n用户问题：\n" + userMessage;

        try {
            String reply = chatClient.prompt()
                    .system(system)
                    .user(userContent)
                    .call()
                    .content();
            return new ChatResult(reply, new ArrayList<>(unique));
        } catch (Exception e) {
            log.error("智能客服模型调用失败", e);
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "模型调用失败: " + shortMessage(e)
            );
        }
    }

    private static String shortMessage(Throwable e) {
        String m = e.getMessage();
        if (m == null || m.isBlank()) {
            m = e.getClass().getSimpleName();
        }
        return m.length() > 400 ? m.substring(0, 400) + "…" : m;
    }

    public record ChatResult(String reply, List<String> sources) {
    }
}
