package com.food.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.domain.po.ChatHistory;
import com.food.domain.vo.ChatHistoryVo;
import com.food.domain.vo.UserVO;
import com.food.mapper.ChatHistoryMapper;
import com.food.service.ChatHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 会话历史表 服务实现类
 * </p>
 *
 * @author clseven
 * @since 2025-12-03
 */
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<com.food.mapper.ChatHistoryMapper, ChatHistory> implements ChatHistoryService {
    @Autowired
    private ChatHistoryMapper chatHistoryMapper; // 注意：如果Mapper是ChatHistoryMapper，需改为对应Mapper

    @Autowired
    private ChatMemory chatMemory;

    private static final Logger logger = LoggerFactory.getLogger(ChatHistoryServiceImpl.class);

    /**
     * 保存当前用户的会话记录（绑定userId+chatId）
     * @param userId 用户唯一标识（从Controller传递，如登录用户ID）
     * @param chatId 会话ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(String userId, String chatId){
        LambdaQueryWrapper<ChatHistory> queryWrapper =
                Wrappers.lambdaQuery(ChatHistory.class)
                        .eq(ChatHistory::getUserId, userId) // 新增：过滤当前用户
                        .eq(ChatHistory::getChatId, chatId);

        ChatHistory ChatHistory = chatHistoryMapper.selectOne(queryWrapper);
        if (Objects.isNull(ChatHistory)){
            ChatHistory = new ChatHistory();
            ChatHistory.setUserId(userId); // 新增：绑定当前用户
            ChatHistory.setChatId(chatId);
            ChatHistory.setCreateTime(LocalDateTime.now());
            chatHistoryMapper.insert(ChatHistory);
        }
    }

    /**
     * 获取当前用户的所有会话ID列表
     * @param userId 用户唯一标识
     * @return 仅当前用户的会话ID列表（按创建时间倒序）
     */
    @Override
    public List<String> getChatIdList(String userId){
        LambdaQueryWrapper<ChatHistory> queryWrapper =
                Wrappers.lambdaQuery(ChatHistory.class)
                        .eq(ChatHistory::getUserId, userId) // 过滤当前用户
                        .orderByDesc(ChatHistory::getCreateTime); // 最新会话在前

        List<ChatHistory> ChatHistoryList = chatHistoryMapper.selectList(queryWrapper);
        return ChatHistoryList.stream()
                .map(ChatHistory::getChatId)
                .collect(Collectors.toList());
    }

    /**
     * 删除当前用户的指定会话记录（仅删自己的）
     * @param userId 用户唯一标识
     * @param chatId 会话ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String userId, String chatId) {
        // 删除条件：userId + chatId（精准删除，避免误删其他用户数据）
        LambdaUpdateWrapper<ChatHistory> deleteWrapper =
                Wrappers.lambdaUpdate(ChatHistory.class)
                        .eq(ChatHistory::getUserId, userId) // 过滤当前用户
                        .eq(ChatHistory::getChatId, chatId);

        chatHistoryMapper.delete(deleteWrapper);
        chatMemory.clear(chatId); // chatId建议设计为全局唯一，若可能重复可改为：chatMemory.clear(userId + "_" + chatId)
    }

    /**
     * 获取当前用户的指定会话
     * @param userId 用户唯一标识
     * @param chatId 会话ID
     * @return 仅当前用户的该会话记录
     */
    @Override
    public ChatHistory getChatHistory(String userId, String chatId) {
        LambdaQueryWrapper<ChatHistory> queryWrapper =
                Wrappers.lambdaQuery(ChatHistory.class)
                        .eq(ChatHistory::getUserId, userId) // 过滤当前用户
                        .eq(ChatHistory::getChatId, chatId);

        return chatHistoryMapper.selectOne(queryWrapper);
    }

    /**
     * 更新会话记录（实体中需包含userId，确保只更新当前用户的数据）
     *
     * @param ChatHistory 会话实体（必须包含userId和主键ID）
     * @return
     */
    @Override
    public boolean updateById(ChatHistory ChatHistory){
        // 可选：添加权限校验（确保只能更新自己的会话）
        String currentUserId = getCurrentUserId(); // 从上下文获取当前登录用户ID
        if (!currentUserId.equals(ChatHistory.getUserId())) {
            throw new SecurityException("无权修改他人的会话记录");
        }

        int affectedRows = chatHistoryMapper.updateById(ChatHistory);
        return affectedRows > 0;
    }

    /**
     * 获取当前用户的所有会话列表（转换为Vo返回）
     * @param userId 用户唯一标识
     * @return 仅当前用户的会话列表（按创建时间倒序）
     */
    @Override
    public List<ChatHistoryVo> getChatHistoryList(String userId){
        LambdaQueryWrapper<ChatHistory> queryWrapper =
                Wrappers.lambdaQuery(ChatHistory.class)
                        .eq(ChatHistory::getUserId, userId) // 过滤当前用户
                        .orderByDesc(ChatHistory::getCreateTime);

        List<ChatHistory> ChatHistoryList = chatHistoryMapper.selectList(queryWrapper);
        logger.info(String.valueOf(ChatHistoryList));
        return ChatHistoryList.stream()
                .map(ChatHistory -> {
                    ChatHistoryVo ChatHistoryVo = new ChatHistoryVo();
                    BeanUtils.copyProperties(ChatHistory, ChatHistoryVo);
                    return ChatHistoryVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 工具方法：获取当前登录用户ID（根据你的权限框架调整，如Spring Security/JWT）
     * 注：也可在Controller层获取后传递到Service，这里是可选的权限校验方案
     */
    private String getCurrentUserId() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserVO userVO = (UserVO) authentication.getPrincipal();
        Integer userId = userVO.getUserId();

        // 临时占位：实际项目替换为真实的用户ID获取逻辑
        return String.valueOf(userId);
    }
}
