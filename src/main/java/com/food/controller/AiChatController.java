package com.food.controller;

import com.food.domain.vo.ChatHistoryMessageVO;
import com.food.domain.vo.ChatHistoryVo;
import com.food.domain.vo.UserVO;
import com.food.result.Result;
import com.food.service.ChatHistoryService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * AI聊天控制器
 * 处理AI对话、会话历史查询、会话删除等核心接口
 * 核心功能：用户与AI的实时流式对话、会话历史管理（查询/删除）
 * @author （可补充作者名）
 * @date （可补充日期）
 */
@RestController
@RequestMapping("/chat")
public class AiChatController {
    // 日志对象，用于记录控制器核心操作日志
    private static final Logger logger = LoggerFactory.getLogger(AiChatController.class);

    /**
     * Spring AI核心客户端，用于调用AI模型生成对话响应
     * 支持流式/非流式调用，封装了AI模型的调用逻辑
     */
    @Resource
    private ChatClient chatClient;

    /**
     * 会话历史服务，用于操作数据库中的会话记录（保存/查询/删除）
     */
    @Autowired
    private ChatHistoryService chatHistoryService;

    /**
     * 会话记忆组件，用于存储/获取AI对话的上下文消息（内存级缓存）
     * 核心作用：维护同一会话ID的上下文，让AI具备多轮对话能力
     */
    private final ChatMemory chatMemory;

    /**
     * 构造函数注入ChatMemory（推荐构造器注入，避免字段注入的循环依赖问题）
     * @param chatMemory 会话记忆组件实例
     */
    public AiChatController(ChatMemory chatMemory) {
        this.chatMemory = chatMemory;
    }

    /**
     * AI实时流式对话接口
     * 核心逻辑：接收用户提问，调用AI模型生成流式响应，同时保存会话记录
     * @param prompt 用户的提问内容（比如"推荐一份早餐菜单"）
     * @param chatId 会话ID，用于标识同一会话的上下文（多轮对话关联）
     * @return Flux<String> AI的流式响应内容（逐段返回，提升用户体验）
     */
    @RequestMapping(produces = "text/event-stream;charset=UTF-8")
    public Flux<String> chat(@RequestParam("prompt") String prompt,
                             @RequestParam("chatId") String chatId) {
        // 记录会话开始日志，便于问题排查
        logger.info("chatId: {},对话中", chatId);
        // 保存当前用户的会话记录（关联userId和chatId，避免多用户数据混淆）
        chatHistoryService.save(getUserId(),chatId);
        // 调用Spring AI的ChatClient发起流式对话请求
        return chatClient.prompt()
                // 设置用户的提问内容
                .user(prompt)
                // 绑定会话ID到上下文，让AI记忆同一会话的历史消息
                .advisors(a ->a.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启流式响应（AI结果分段返回，而非一次性返回）
                .stream()
                // 只返回AI响应的文本内容（过滤其他元数据）
                .content();
    }

    /**
     * 获取当前登录用户的所有会话列表
     * 核心作用：前端展示用户的历史会话列表（比如左侧会话栏）
     * @return List<ChatHistoryVo> 会话列表VO（封装了会话ID等核心信息）
     */
    @RequestMapping("/history/list")
    public List<ChatHistoryVo> getChatHistoryList(){
        // 调用服务层，根据当前用户ID查询专属会话列表
        return chatHistoryService.getChatHistoryList(getUserId());
    }

    /**
     * 获取指定会话的详细消息记录
     * 核心作用：展示某一会话的完整聊天记录（用户提问+AI回答）
     * @param chatId 会话ID，指定要查询的会话
     * @return List<ChatHistoryMessageVO> 会话消息列表VO（封装角色、内容等）
     */
    @RequestMapping("/history/message/list")
    public List<ChatHistoryMessageVO> getChatHistory(@RequestParam("chatId") String chatId) {
        logger.info("chatId: {}\n", chatId);
        // 从会话记忆中获取该chatId的所有消息记录（用户/AI的对话上下文）
        List<Message> messages = chatMemory.get(chatId);
        // 将Spring AI的Message对象转换为前端需要的VO对象
        return messages.stream().map(ChatHistoryMessageVO::new).toList();
    }

    /**
     * 删除指定的会话记录
     * 核心作用：删除用户的某条历史会话（同时删除数据库记录和内存中的上下文）
     * @param chatId 要删除的会话ID
     * @return Result<Void> 操作结果（成功/失败）
     */
    @RequestMapping(value = "/delete")
    public Result<Void> delete(@RequestParam("chatId") String chatId){
        // 调用服务层删除当前用户的指定会话（关联userId，避免误删其他用户数据）
        chatHistoryService.delete(getUserId(),chatId);
        // 返回删除成功的统一结果
        return Result.success();
    }

    /**
     * 工具方法：获取当前登录用户的ID（字符串格式）
     * 核心逻辑：从Spring Security的上下文获取认证信息，解析出用户ID
     * @return String 当前登录用户的ID（Integer转String，适配数据库字段类型）
     */
    String getUserId(){
        // 获取Spring Security的认证上下文（存储当前登录用户信息）
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 从认证信息中获取用户VO对象（自定义的UserVO，存储用户核心信息）
        UserVO userVO = (UserVO) authentication.getPrincipal();
        // 获取用户ID（Integer类型）
        Integer userId = userVO.getUserId();
        // 转换为String类型，适配Service层的参数要求
        return String.valueOf(userId);
    }
}