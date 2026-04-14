package com.locallife.platform.chat.dto;

import java.util.List;

public record ChatResponse(String reply, List<String> sources) {
}
