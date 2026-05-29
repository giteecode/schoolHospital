package com.hospital.controller;

import com.hospital.annotation.OperationLog;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.dto.CreateConversationDTO;
import com.hospital.dto.SendMessageDTO;
import com.hospital.entity.ChatConversation;
import com.hospital.entity.ChatMessage;
import com.hospital.service.ChatService;
import com.hospital.utils.UserContext;
import com.hospital.vo.ConversationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 获取会话列表
     */
    @GetMapping("/conversations")
    public Result<List<ConversationVO>> getConversationList() {
        Long userId = UserContext.getUserId();
        Integer userType = UserContext.getUserType();

        List<ConversationVO> conversations = chatService.getConversationList(userId, userType);
        return Result.success(conversations);
    }

    /**
     * 获取会话历史消息
     */
    @GetMapping("/conversations/{conversationId}/messages")
    public Result<PageResult<ChatMessage>> getConversationMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();

        PageResult<ChatMessage> messages = chatService.getConversationMessages(
                conversationId, userId, page, pageSize);
        return Result.success(messages);
    }

    /**
     * 发送消息
     */
    @OperationLog("发送聊天消息")
    @PostMapping("/messages")
    public Result<ChatMessage> sendMessage(@Valid @RequestBody SendMessageDTO dto) {
        Long senderId = UserContext.getUserId();
        Integer senderType = UserContext.getUserType();

        ChatMessage message = chatService.sendMessage(dto, senderId, senderType);
        return Result.success(message);
    }

    /**
     * 标记会话已读
     */
    @OperationLog("标记会话已读")
    @PutMapping("/conversations/{conversationId}/read")
    public Result<Void> markAsRead(@PathVariable Long conversationId) {
        Long userId = UserContext.getUserId();
        Integer userType = UserContext.getUserType();

        chatService.markAsRead(conversationId, userId, userType);
        return Result.success();
    }

    /**
     * 创建或获取会话
     */
    @OperationLog("创建聊天会话")
    @PostMapping("/conversations")
    public Result<ChatConversation> createOrGetConversation(@Valid @RequestBody CreateConversationDTO dto) {
        Long userId = UserContext.getUserId();
        Integer userType = UserContext.getUserType();

        ChatConversation conversation = chatService.createOrGetConversation(dto, userId, userType);
        return Result.success(conversation);
    }

    /**
     * 获取未读消息总数
     */
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = UserContext.getUserId();
        Integer userType = UserContext.getUserType();

        Integer count = chatService.getUnreadCount(userId, userType);
        return Result.success(count);
    }
}
