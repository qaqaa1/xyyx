package com.locallife.platform.chat;

import com.locallife.platform.chat.dto.ChatRequest;
import com.locallife.platform.chat.dto.ChatResponse;
import com.locallife.platform.ratelimit.SlidingWindowRateLimit;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/complete")
    @SlidingWindowRateLimit(maxRequests = 20, windowSeconds = 60)
    public ChatResponse complete(@Valid @RequestBody ChatRequest request) {
        ChatService.ChatResult r = chatService.complete(request.message());
        return new ChatResponse(r.reply(), r.sources());
    }
}
