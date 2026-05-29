package com.hospital.utils;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.JsonUtils;
import io.reactivex.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 通义千问API工具类
 */
@Slf4j
@Component
public class QianWenUtil {

    @Value("${qianwen.api.key:}")
    private String apiKey;

    @Value("${qianwen.model:qwen-plus}")
    private String model;

    /**
     * 发送消息到通义千问
     *
     * @param userMessage 用户消息
     * @param systemPrompt 系统提示词
     * @return AI回复
     */
    public String chat(String userMessage, String systemPrompt) {
        try {
            Generation gen = new Generation();

            List<Message> messages = new ArrayList<>();

            // 添加系统提示词
            if (systemPrompt != null && !systemPrompt.isEmpty()) {
                Message systemMsg = Message.builder()
                        .role(Role.SYSTEM.getValue())
                        .content(systemPrompt)
                        .build();
                messages.add(systemMsg);
            }

            // 添加用户消息
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(userMessage)
                    .build();
            messages.add(userMsg);

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(messages)
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = gen.call(param);

            if (result != null && result.getOutput() != null && result.getOutput().getChoices() != null) {
                return result.getOutput().getChoices().get(0).getMessage().getContent();
            }

            return "抱歉，AI服务暂时无法响应，请稍后再试。";

        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            log.error("调用通义千问API失败", e);
            return "抱歉，AI服务出现异常，请稍后再试。";
        }
    }

    /**
     * 患者健康咨询
     *
     * @param userMessage 用户消息
     * @param contextInfo 上下文信息（病历等）
     * @return AI回复
     */
    public String patientChat(String userMessage, String contextInfo) {
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一个专业的医疗健康助手，为患者提供健康咨询服务。");
        systemPrompt.append("你的职责是：");
        systemPrompt.append("1. 回答患者的健康问题，提供专业的医疗建议");
        systemPrompt.append("2. 解释医学术语，帮助患者理解病情");
        systemPrompt.append("3. 提供就医指导和健康管理建议");
        systemPrompt.append("4. 注意：你不能替代医生诊断，遇到严重问题应建议患者及时就医");

        if (contextInfo != null && !contextInfo.isEmpty()) {
            systemPrompt.append("\n\n患者相关信息：").append(contextInfo);
        }

        return chat(userMessage, systemPrompt.toString());
    }

    /**
     * 医生诊疗辅助
     *
     * @param userMessage 用户消息
     * @param contextInfo 上下文信息（患者病历等）
     * @return AI回复
     */
    public String doctorChat(String userMessage, String contextInfo) {
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一个专业的医疗诊断辅助系统，为医生提供诊疗支持。");
        systemPrompt.append("你的职责是：");
        systemPrompt.append("1. 根据症状和检查结果，提供可能的诊断建议");
        systemPrompt.append("2. 推荐相关的检查项目和治疗方案");
        systemPrompt.append("3. 提供药物使用建议和注意事项");
        systemPrompt.append("4. 分析病历信息，辅助医生做出更准确的判断");
        systemPrompt.append("5. 注意：所有建议仅供参考，最终诊断由医生决定");

        if (contextInfo != null && !contextInfo.isEmpty()) {
            systemPrompt.append("\n\n患者病历信息：").append(contextInfo);
        }

        return chat(userMessage, systemPrompt.toString());
    }

    /**
     * 流式调用通义千问API
     *
     * @param userMessage 用户消息
     * @param systemPrompt 系统提示词
     * @param historyMessages 历史消息列表
     * @param emitter SSE发射器
     * @return 完整的AI回复内容
     */
    public String chatStream(String userMessage, String systemPrompt, List<Message> historyMessages, SseEmitter emitter) {
        try {
            Generation gen = new Generation();

            List<Message> messages = new ArrayList<>();

            // 添加系统提示词
            if (systemPrompt != null && !systemPrompt.isEmpty()) {
                Message systemMsg = Message.builder()
                        .role(Role.SYSTEM.getValue())
                        .content(systemPrompt)
                        .build();
                messages.add(systemMsg);
            }

            // 添加历史消息
            if (historyMessages != null && !historyMessages.isEmpty()) {
                messages.addAll(historyMessages);
            }

            // 添加用户消息
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content(userMessage)
                    .build();
            messages.add(userMsg);

            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(messages)
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .incrementalOutput(true) // 启用增量输出
                    .build();

            // 流式调用
            Flowable<GenerationResult> resultFlowable = gen.streamCall(param);

            StringBuilder fullContent = new StringBuilder();

            resultFlowable.blockingForEach(result -> {
                if (result != null && result.getOutput() != null && result.getOutput().getChoices() != null) {
                    String content = result.getOutput().getChoices().get(0).getMessage().getContent();
                    if (content != null && !content.isEmpty()) {
                        fullContent.append(content);
                        // 发送增量内容
                        emitter.send(SseEmitter.event()
                                .data(content)
                                .name("message"));
                    }
                }
            });

            // 发送完成信号
            emitter.send(SseEmitter.event()
                    .data("[DONE]")
                    .name("done"));
            emitter.complete();

            log.info("流式输出完成，总长度: {}", fullContent.length());

            return fullContent.toString();

        } catch (Exception e) {
            log.error("流式调用通义千问API失败", e);
            try {
                emitter.send(SseEmitter.event()
                        .data("抱歉，AI服务出现异常，请稍后再试。")
                        .name("error"));
                emitter.completeWithError(e);
            } catch (IOException ioException) {
                log.error("发送错误消息失败", ioException);
            }
            return null;
        }
    }

    /**
     * 患者健康咨询（流式）
     *
     * @param userMessage 用户消息
     * @param contextInfo 上下文信息
     * @param historyMessages 历史消息
     * @param emitter SSE发射器
     * @return 完整的AI回复
     */
    public String patientChatStream(String userMessage, String contextInfo, List<Message> historyMessages, SseEmitter emitter) {
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一个专业的医疗健康助手，为患者提供健康咨询服务。");
        systemPrompt.append("你的职责是：");
        systemPrompt.append("1. 回答患者的健康问题，提供专业的医疗建议");
        systemPrompt.append("2. 解释医学术语，帮助患者理解病情");
        systemPrompt.append("3. 提供就医指导和健康管理建议");
        systemPrompt.append("4. 注意：你不能替代医生诊断，遇到严重问题应建议患者及时就医");

        if (contextInfo != null && !contextInfo.isEmpty()) {
            systemPrompt.append("\n\n患者相关信息：").append(contextInfo);
        }

        return chatStream(userMessage, systemPrompt.toString(), historyMessages, emitter);
    }

    /**
     * 医生诊疗辅助（流式）
     *
     * @param userMessage 用户消息
     * @param contextInfo 上下文信息
     * @param historyMessages 历史消息
     * @param emitter SSE发射器
     * @return 完整的AI回复
     */
    public String doctorChatStream(String userMessage, String contextInfo, List<Message> historyMessages, SseEmitter emitter) {
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一个专业的医疗诊断辅助系统，为医生提供诊疗支持。");
        systemPrompt.append("你的职责是：");
        systemPrompt.append("1. 根据症状和检查结果，提供可能的诊断建议");
        systemPrompt.append("2. 推荐相关的检查项目和治疗方案");
        systemPrompt.append("3. 提供药物使用建议和注意事项");
        systemPrompt.append("4. 分析病历信息，辅助医生做出更准确的判断");
        systemPrompt.append("5. 注意：所有建议仅供参考，最终诊断由医生决定");

        if (contextInfo != null && !contextInfo.isEmpty()) {
            systemPrompt.append("\n\n患者病历信息：").append(contextInfo);
        }

        return chatStream(userMessage, systemPrompt.toString(), historyMessages, emitter);
    }
}
