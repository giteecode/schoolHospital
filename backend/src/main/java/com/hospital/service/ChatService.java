package com.hospital.service;

import com.hospital.dto.CreateConversationDTO;
import com.hospital.dto.SendMessageDTO;
import com.hospital.entity.ChatConversation;
import com.hospital.entity.ChatMessage;
import com.hospital.common.PageResult;
import com.hospital.vo.ConversationVO;

import java.util.List;

/**
 * 聊天服务接口
 */
public interface ChatService {

    /**
     * 获取会话列表
     *
     * @param userId   用户ID
     * @param userType 用户类型：1-患者，2-医生
     * @return 会话列表
     */
    List<ConversationVO> getConversationList(Long userId, Integer userType);

    /**
     * 获取会话历史消息
     *
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @param page           页码
     * @param pageSize       每页大小
     * @return 分页消息列表
     */
    PageResult<ChatMessage> getConversationMessages(Long conversationId, Long userId, Integer page, Integer pageSize);

    /**
     * 发送消息
     *
     * @param dto      发送消息DTO
     * @param senderId 发送者ID
     * @param senderType 发送者类型
     * @return 消息对象
     */
    ChatMessage sendMessage(SendMessageDTO dto, Long senderId, Integer senderType);

    /**
     * 标记会话已读
     *
     * @param conversationId 会话ID
     * @param userId         用户ID
     * @param userType       用户类型
     */
    void markAsRead(Long conversationId, Long userId, Integer userType);

    /**
     * 创建或获取会话
     *
     * @param dto    创建会话DTO
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 会话对象
     */
    ChatConversation createOrGetConversation(CreateConversationDTO dto, Long userId, Integer userType);

    /**
     * 获取未读消息总数
     *
     * @param userId   用户ID
     * @param userType 用户类型
     * @return 未读消息总数
     */
    Integer getUnreadCount(Long userId, Integer userType);
}
