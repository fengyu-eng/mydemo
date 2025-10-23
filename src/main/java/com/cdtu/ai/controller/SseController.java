package com.cdtu.ai.controller;

import com.cdtu.ai.enums.SSEMsgType;
import com.cdtu.ai.utils.SSEServer;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

/**
 * SSE连接控制器，负责处理客户端的SSE连接请求
 * 核心职责：接收客户端请求，通过SSEServer工具类处理实际业务逻辑
 */
@Slf4j
@RestController
@RequestMapping("/sse")
public class SseController {

    /**
     * 创建SSE连接
     * 客户端通过EventSource连接到此接口建立长连接
     *
     * @param userId 用户唯一标识（必填）
     * @return SseEmitter 用于推送消息的发射器
     */
    @GetMapping("/connect")
    public SseEmitter connectSSE(@RequestParam String userId) {
        // 1. 验证参数
        if (userId == null || userId.trim().isEmpty()) {
            log.error("创建SSE连接失败，userId为空");
            return new SseEmitter(0L); // 返回立即超时的Emitter，告知客户端失败
        }

        try {
            // 2. 通过SSEServer工具类创建连接（核心逻辑委托给工具类）
            return SSEServer.connect(userId);
        } catch (Exception e) {
            log.error("创建SSE连接失败，userId: {}", userId, e);
            return new SseEmitter(0L);
        }
    }

    /**
     * 发送单条消息给指定用户
     *
     * @param userId  用户唯一标识
     * @param message 消息内容
     * @return 操作结果
     */
    @GetMapping("/sendMessage")
    public ResponseEntity<String> sendMessage(
            @RequestParam String userId,
            @RequestParam String message) {
        if (userId == null || userId.trim().isEmpty() || message == null) {
            return ResponseEntity.badRequest().body("userId和message不能为空");
        }

        try {
            SSEServer.sendMessage(userId, message, SSEMsgType.MESSAGE);
            return ResponseEntity.ok("消息发送成功");
        } catch (Exception e) {
            log.error("发送消息失败，userId: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("消息发送失败");
        }
    }

    /**
     * 发送消息给所有在线用户
     *
     * @param message 消息内容
     * @return 操作结果
     */
    @GetMapping("/sendMessageAll")
    public ResponseEntity<String> sendMessageAll(@RequestParam String message) {
        if (message == null) {
            return ResponseEntity.badRequest().body("message不能为空");
        }

        try {
            SSEServer.sendMessageToAllUsers(message);
            return ResponseEntity.ok("消息已广播给所有用户");
        } catch (Exception e) {
            log.error("广播消息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("广播消息失败");
        }
    }

    /**
     * 主动关闭SSE连接
     * 供客户端主动断开连接时调用
     *
     * @param userId 用户唯一标识
     * @return 操作结果
     */
    @PostMapping("/disconnect")
    public ResponseEntity<String> disconnectSSE(@RequestParam String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("userId不能为空");
        }

        try {
            SSEServer.stopServer(userId);
            return ResponseEntity.ok("SSE连接已关闭，用户ID：" + userId);
        } catch (Exception e) {
            log.error("关闭SSE连接失败，用户ID：{}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("关闭连接失败");
        }
    }

    /**
     * 获取当前在线人数
     * 用于监控系统连接状态
     *
     * @return 在线人数
     */
    @GetMapping("/onlineCount")
    public ResponseEntity<Integer> getOnlineCount() {
        try {
            return ResponseEntity.ok(SSEServer.getOnlineCount());
        } catch (Exception e) {
            log.error("获取在线人数失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(-1);
        }
    }
}
