package com.yiheng.healthyassistant.controller;

import com.yiheng.healthyassistant.common.ApiResponse;
import com.yiheng.healthyassistant.dto.ChatSendDto;
import com.yiheng.healthyassistant.security.SecurityUtil;
import com.yiheng.healthyassistant.service.AiRateLimitService;
import com.yiheng.healthyassistant.service.IAiChatService;
import com.yiheng.healthyassistant.vo.chat.ChatMessageVo;
import com.yiheng.healthyassistant.vo.chat.ChatSessionVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 智能问答 API
 *
 * @author 梁毅恒
 */
@RestController
@RequestMapping("/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final IAiChatService     chatService;
    private final AiRateLimitService rateLimitService;

    /** GET /v1/chat/remaining — 查询今日剩余 AI 调用次数 */
    @GetMapping("/remaining")
    public ApiResponse<AiRateLimitService.RemainingVo> getRemaining() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(rateLimitService.getRemaining(userId));
    }

    /** GET /v1/chat/sessions — 会话列表（最新在前） */
    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionVo>> getSessions() {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(chatService.getUserSessions(userId));
    }

    /** POST /v1/chat/session — 新建会话，响应 { sessionId } */
    @PostMapping("/session")
    public ApiResponse<Map<String, Long>> newSession() {
        Long userId    = SecurityUtil.getCurrentUserId();
        Long sessionId = chatService.createNewSession(userId);
        return ApiResponse.success(Map.of("sessionId", sessionId));
    }

    /** DELETE /v1/chat/session/{sessionId} — 删除会话及全部消息 */
    @DeleteMapping("/session/{sessionId}")
    public ApiResponse<Void> deleteSession(@PathVariable Long sessionId) {
        Long userId = SecurityUtil.getCurrentUserId();
        chatService.deleteSession(userId, sessionId);
        return ApiResponse.success(null);
    }

    /** GET /v1/chat/history/{sessionId} — 会话历史（不含 system） */
    @GetMapping("/history/{sessionId}")
    public ApiResponse<List<ChatMessageVo>> getHistory(@PathVariable Long sessionId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(chatService.getSessionHistory(userId, sessionId));
    }

    /** POST /v1/chat/send — 发消息，返回 AI 回复 */
    @PostMapping("/send")
    public ApiResponse<ChatMessageVo> sendMessage(@RequestBody ChatSendDto dto) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ApiResponse.success(
                chatService.sendAndReply(userId, dto.getSessionId(), dto.getContent()));
    }
}