package com.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.AiChatDTO;
import com.hospital.vo.AiChatHistoryVO;
import com.hospital.vo.AiChatSessionVO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI对话服务接口
 */
public interface AiChatService {

    /**
     * 患者AI对话
     *
     * @param chatDTO 对话请求
     * @return AI回复
     */
    String patientChat(AiChatDTO chatDTO);

    /**
     * 患者AI对话（流式）
     *
     * @param chatDTO 对话请求
     * @return SSE发射器
     */
    SseEmitter patientChatStream(AiChatDTO chatDTO);

    /**
     * 医生AI对话
     *
     * @param chatDTO 对话请求
     * @return AI回复
     */
    String doctorChat(AiChatDTO chatDTO);

    /**
     * 医生AI对话（流式）
     *
     * @param chatDTO 对话请求
     * @return SSE发射器
     */
    SseEmitter doctorChatStream(AiChatDTO chatDTO);

    /**
     * 获取用户对话会话列表（分页）
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 会话列表分页
     */
    Page<AiChatSessionVO> getChatSessions(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取会话的对话历史
     *
     * @param sessionId 会话ID
     * @return 对话历史列表
     */
    Page<AiChatHistoryVO> getSessionHistory(Long sessionId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户对话历史（分页）- 兼容旧接口
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 对话历史分页
     */
    Page<AiChatHistoryVO> getChatHistory(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 删除对话历史
     *
     * @param id 对话ID
     */
    void deleteChatHistory(Long id);

    /**
     * 删除会话
     *
     * @param sessionId 会话ID
     */
    void deleteSession(Long sessionId);

    /**
     * 清空用户对话历史
     *
     * @param userId 用户ID
     */
    void clearChatHistory(Long userId);
}
