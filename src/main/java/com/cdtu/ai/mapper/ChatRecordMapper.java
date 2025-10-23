package com.cdtu.ai.mapper;

import com.cdtu.ai.entity.ChatRecord;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ChatRecordMapper {
    // 新增对话记录
    void insert(ChatRecord record);

    // 根据用户ID查询所有对话记录（按时间倒序）
    List<ChatRecord> selectByUserId(String userId);

    // 删除指定ID的对话记录
    int deleteById(Integer id);
}
