package com.food.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.food.domain.po.ChatHistory;
import com.food.domain.vo.ChatHistoryVo;

import java.util.List;

public interface ChatHistoryService extends IService<ChatHistory> {

    /**
     * 保存当前用户的会话记录（绑定用户+会话ID）
     * @param userId 用户唯一标识（如登录用户ID）
     * @param chatId 会话ID
     */
    void save(String userId, String chatId);

    /**
     * 删除当前用户的指定会话记录（仅删自己的）
     * @param userId 用户唯一标识
     * @param chatId 会话ID
     */
    void delete(String userId, String chatId);

    /**
     * 获取当前用户的指定会话
     * @param userId 用户唯一标识
     * @param chatId 会话ID
     * @return 当前用户的该会话记录（不会查到其他用户的）
     */
    ChatHistory getChatHistory(String userId, String chatId);

    /**
     * 更新会话记录（实体中需包含userId，确保只更新当前用户的数据）
     *
     * @param chatHistory 会话记录实体（必须包含userId和主键ID）
     * @return
     */
    @Override // 复用IService的updateById方法，无需重复定义，若需自定义可保留
    boolean updateById(ChatHistory chatHistory);

    /**
     * 获取当前用户的所有会话列表
     * @param userId 用户唯一标识
     * @return 当前用户的全部会话列表（按创建时间倒序，方便查看最新会话）
     */
    List<ChatHistoryVo> getChatHistoryList(String userId);

    /**
     * （可选）获取当前用户的会话ID列表（仅返回ID，适合快速展示会话列表）
     * @param userId 用户唯一标识
     * @return 当前用户的所有会话ID
     */
    List<String> getChatIdList(String userId);
}