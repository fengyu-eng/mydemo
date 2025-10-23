package com.cdtu.ai.service.impl;

import com.cdtu.ai.entity.ChatRecord;
import com.cdtu.ai.mapper.ChatRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class ChatServiceImpl {

    @Autowired
    private ChatRecordMapper chatRecordMapper;

    // 保存对话记录
    public Integer saveChatRecord(String userId, String content) {
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setContent(content);
        record.setCreateTime(LocalDateTime.now());; // 设置当前时间

        chatRecordMapper.insert(record);
        return record.getId(); // 返回自增ID
    }

    // 获取用户的所有对话记录
    public List<ChatRecord> getUserChatRecords(String userId) {
        return chatRecordMapper.selectByUserId(userId);
    }

    // 删除指定对话记录
    public boolean deleteChatRecord(Integer id) {
        int rows = chatRecordMapper.deleteById(id);
        return rows > 0;
    }
}
