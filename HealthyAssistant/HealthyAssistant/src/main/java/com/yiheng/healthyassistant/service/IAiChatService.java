package com.yiheng.healthyassistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yiheng.healthyassistant.entity.AiChat;
import com.yiheng.healthyassistant.vo.chat.ChatMessageVo;
import com.yiheng.healthyassistant.vo.chat.ChatSessionVo;

import java.util.List;

public interface IAiChatService extends IService<AiChat> {
    List<ChatSessionVo> getUserSessions(Long userId);
    Long createNewSession(Long userId);
    void deleteSession(Long userId, Long sessionId);
    List<ChatMessageVo> getSessionHistory(Long userId, Long sessionId);
    ChatMessageVo sendAndReply(Long userId, Long sessionId, String content);
    void refreshSystemPrompt(Long userId, Long sessionId);
}