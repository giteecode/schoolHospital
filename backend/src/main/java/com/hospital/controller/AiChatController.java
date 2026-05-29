package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.annotation.OperationLog;
import com.hospital.common.Result;
import com.hospital.dto.AiChatDTO;
import com.hospital.service.AiChatService;
import com.hospital.utils.UserContext;
import com.hospital.vo.AiChatHistoryVO;
import com.hospital.vo.AiChatSessionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.validation.Valid;

/**
 * AI对话控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/ai-chat")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 患者AI对话
     */
    @PostMapping("/patient")
    public Result<String> patientChat(@Valid @RequestBody AiChatDTO chatDTO) {
        String response = aiChatService.patientChat(chatDTO);
        return Result.success(response);
    }

    /**
     * 患者AI对话（流式）
     */
    @PostMapping("/patient/stream")
    public SseEmitter patientChatStream(@Valid @RequestBody AiChatDTO chatDTO) {
        log.info("患者流式对话请求: {}", chatDTO.getMessage());
        return aiChatService.patientChatStream(chatDTO);
    }

    /**
     * 医生AI对话
     */
    @PostMapping("/doctor")
    public Result<String> doctorChat(@Valid @RequestBody AiChatDTO chatDTO) {
        String response = aiChatService.doctorChat(chatDTO);
        return Result.success(response);
    }

    /**
     * 医生AI对话（流式）
     */
    @PostMapping("/doctor/stream")
    public SseEmitter doctorChatStream(@Valid @RequestBody AiChatDTO chatDTO) {
        log.info("医生流式对话请求: {}", chatDTO.getMessage());
        return aiChatService.doctorChatStream(chatDTO);
    }

    /**
     * 获取对话会话列表
     */
    @GetMapping("/sessions")
    public Result<Page<AiChatSessionVO>> getChatSessions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<AiChatSessionVO> page = aiChatService.getChatSessions(userId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取会话的对话历史
     */
    @GetMapping("/sessions/{sessionId}/history")
    public Result<Page<AiChatHistoryVO>> getSessionHistory(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "50") Integer pageSize) {
        Page<AiChatHistoryVO> page = aiChatService.getSessionHistory(sessionId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 删除会话
     */
    @OperationLog("删除AI对话会话")
    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> deleteSession(@PathVariable Long sessionId) {
        aiChatService.deleteSession(sessionId);
        return Result.success("删除成功");
    }

    /**
     * 获取对话历史（兼容旧接口）
     */
    @GetMapping("/history")
    public Result<Page<AiChatHistoryVO>> getChatHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        Page<AiChatHistoryVO> page = aiChatService.getChatHistory(userId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 删除对话历史
     */
    @OperationLog("删除AI对话历史")
    @DeleteMapping("/history/{id}")
    public Result<Void> deleteChatHistory(@PathVariable Long id) {
        aiChatService.deleteChatHistory(id);
        return Result.success("删除成功");
    }

    /**
     * 清空对话历史
     */
    @OperationLog("清空AI对话历史")
    @DeleteMapping("/history/clear")
    public Result<Void> clearChatHistory() {
        Long userId = UserContext.getUserId();
        aiChatService.clearChatHistory(userId);
        return Result.success("清空成功");
    }
}
