package com.food.ai.advisor;

import com.food.domain.vo.UserVO;
import com.food.service.ChatHistoryService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.core.Ordered;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Slf4j
public class ChatUserHistoryAdvisor implements BaseChatMemoryAdvisor {

    // 修复：变量名改为小写（符合Java规范）
    private final String defaultConversationId;
    private final Integer order;
    private final ChatHistoryService chatHistoryService;

    // 私有构造器（参数校验）
    private ChatUserHistoryAdvisor(String defaultConversationId,
                                   ChatHistoryService chatHistoryService,
                                   Integer order) {
        // 修复：变量名小写 + 弃用方法替换
        if (Objects.isNull(chatHistoryService)) {
            throw new IllegalArgumentException("chatHistoryService cannot be null");
        }
        // 替换为hasText（非弃用），等价于!null && !"" && !空白字符
        if (!StringUtils.hasText(defaultConversationId)) {
            throw new IllegalArgumentException("defaultConversationId cannot be empty");
        }
        if (Objects.isNull(order)) {
            throw new IllegalArgumentException("order cannot be null");
        }
        this.defaultConversationId = defaultConversationId;
        this.chatHistoryService = chatHistoryService;
        this.order = order;
    }

    /**
     * 核心逻辑：请求前置处理，提取userId + 会话ID并保存
     */
    @Override
    public ChatClientRequest before(final ChatClientRequest chatClientRequest, final AdvisorChain advisorChain) {
        // 1. 获取userId（带完整空值校验）
        String userId = getUserId();
        // 用hasText做非空判断（无弃用风险）
        if (!StringUtils.hasText(userId)) {
            log.warn("当前请求未获取到有效userId（userId={}），跳过会话记录保存", userId);
            return chatClientRequest;
        }

        // 2. 获取会话ID
        String conversationId = getConversationId(chatClientRequest.context(), this.defaultConversationId);

        // 3. 保存会话记录（修复：变量名小写）
        chatHistoryService.save(userId, conversationId);
        log.debug("成功保存用户[{}]的会话记录，会话ID：{}", userId, conversationId);

        return chatClientRequest;
    }

    /**
     * 修复：增加全量空值校验 + 异常捕获，避免NPE和类型转换异常
     */
    private String getUserId() {
        // 步骤1：校验SecurityContext是否为空
        SecurityContext securityContext = SecurityContextHolder.getContext();
        if (Objects.isNull(securityContext)) {
            log.warn("Security上下文为空，无法获取用户ID");
            return null;
        }

        // 步骤2：校验Authentication是否为空（解决核心NPE）
        Authentication authentication = securityContext.getAuthentication();
        if (Objects.isNull(authentication)) {
            log.warn("当前请求无认证信息（用户未登录/Token无效），无法获取用户ID");
            return null;
        }

        // 步骤3：校验Principal是否为空
        Object principal = authentication.getPrincipal();
        if (Objects.isNull(principal)) {
            log.warn("认证信息中无用户主体，无法获取用户ID");
            return null;
        }

        // 步骤4：过滤匿名用户（Spring默认匿名用户为字符串"anonymousUser"）
        if (principal instanceof String && "anonymousUser".equals(principal)) {
            log.warn("当前为匿名用户，无有效用户ID");
            return null;
        }

        // 步骤5：安全转换为UserVO并提取userId
        try {
            UserVO userVO = (UserVO) principal;
            Integer userIdInt = userVO.getUserId();
            // 校验userIdInt是否为空
            if (Objects.isNull(userIdInt)) {
                log.warn("UserVO中的用户ID为空");
                return null;
            }
            // 转换为String类型
            return String.valueOf(userIdInt);
        } catch (ClassCastException e) {
            log.error("Principal类型转换失败，无法解析UserVO，Principal类型：{}", principal.getClass().getName(), e);
            return null;
        }
    }

    @Override
    public ChatClientResponse after(final ChatClientResponse chatClientResponse, final AdvisorChain advisorChain) {
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return order;
    }

    // 构建器（修复：变量名小写）
    public static Builder builder(ChatHistoryService chatHistoryService) {
        return new Builder(chatHistoryService);
    }

    public static final class Builder {

        private String defaultConversationId = ChatMemory.DEFAULT_CONVERSATION_ID;
        private Integer order = Ordered.HIGHEST_PRECEDENCE + 99;
        // 修复：变量名小写
        private final ChatHistoryService chatHistoryService;

        // 修复：变量名小写
        private Builder(ChatHistoryService chatHistoryService) {
            this.chatHistoryService = chatHistoryService;
        }

        public ChatUserHistoryAdvisor.Builder defaultConversationId(String defaultConversationId) {
            this.defaultConversationId = defaultConversationId;
            return this;
        }

        public ChatUserHistoryAdvisor.Builder order(Integer order) {
            this.order = order;
            return this;
        }

        // 修复：变量名小写
        public ChatUserHistoryAdvisor build() {
            return new ChatUserHistoryAdvisor(this.defaultConversationId,
                    this.chatHistoryService,
                    this.order);
        }
    }
}