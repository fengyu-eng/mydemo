package com.cdtu.ai.controller;

import com.cdtu.ai.entity.ChatRecord;
import com.cdtu.ai.service.impl.ChatServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatServiceImpl chatService;

    // 保存对话记录
    @PostMapping("/records")
    public ResponseEntity<Map<String, Object>> saveRecord(
            @RequestParam String userId,
            @RequestParam String content) {

        Map<String, Object> response = new HashMap<>();
        try {
            Integer id = chatService.saveChatRecord(userId, content);
            response.put("success", true);
            response.put("id", id); // 返回自增ID
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "保存失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 获取用户所有对话记录
    @GetMapping("/records/{userId}")
    public ResponseEntity<Map<String, Object>> getUserRecords(@PathVariable String userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ChatRecord> records = chatService.getUserChatRecords(userId);
            response.put("success", true);
            response.put("records", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "查询失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // 删除对话记录
    @DeleteMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> deleteRecord(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = chatService.deleteChatRecord(id);
            response.put("success", success);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "删除失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
