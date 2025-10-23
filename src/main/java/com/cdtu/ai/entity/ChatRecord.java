package com.cdtu.ai.entity;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@ToString

public class ChatRecord {

    private Integer id;
    private String userId;
    private String content;
    private LocalDateTime createTime;
}
