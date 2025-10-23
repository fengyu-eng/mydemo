package com.cdtu.ai.utils;

import com.cdtu.ai.enums.SSEMsgType;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
public class SSEServer {
    // 使用线程安全的ConcurrentHashMap存储用户连接
    private static final Map<String, SseEmitter> seeClient = new ConcurrentHashMap<>();
    // 存储每个连接的心跳定时器
    private static final Map<String, ScheduledFuture<?>> heartbeatTimers = new ConcurrentHashMap<>();
    // 在线人数统计
    private static final AtomicInteger onlineCounts = new AtomicInteger();
    // 心跳间隔时间（30秒）
    private static final long HEARTBEAT_INTERVAL = 30_000;

    // 连接sse服务器
    public static SseEmitter connect(String userId) {
        // 设置超时时间为3600秒（1小时），而不是0（永不过期）
        SseEmitter sseEmitter = new SseEmitter(3600_000L);
        HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
        if (response != null) {
            response.setContentType("text/event-stream");  // 必须：标识为SSE流
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Cache-Control", "no-cache");  // 禁止缓存
            response.setHeader("Connection", "keep-alive");  // 保持连接
            response.setHeader("X-Accel-Buffering", "no");  // 禁止代理缓冲（如Nginx）
        }
        // 注册sse的回调方法
        sseEmitter.onCompletion(completionCallback(userId));
        sseEmitter.onError(errorCallBack(userId));
        sseEmitter.onTimeout(timeoutCallback(userId));

        seeClient.put(userId, sseEmitter);
        log.info("当前创建新的sse连接,用户id为:{}", userId);
        onlineCounts.getAndIncrement();

        // 新增：发送连接成功的初始消息
        try {
            SseEmitter.SseEventBuilder initMsg = SseEmitter.event()
                    .id(userId)
                    .name("open")  // 事件名为"open"，前端可监听
                    .data("连接成功，userId: " + userId);
            sseEmitter.send(initMsg);
        } catch (IOException e) {
            log.error("发送初始连接消息失败，用户ID:{}", userId, e);
            removeConnection(userId);  // 发送失败直接移除连接
            return null;  // 告知前端连接失败
        }

        // 启动心跳定时器
        startHeartbeat(userId);

        return sseEmitter;
    }

    // 启动心跳机制
    private static void startHeartbeat(String userId) {
        // 使用调度线程池定期发送心跳
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
            try {
                // 发送心跳消息，使用自定义事件类型
                sendMessage(userId, "heartbeat", SSEMsgType.CUSTOM_EVENT);
            } catch (Exception e) {
                log.error("发送心跳失败，用户ID:{}", userId, e);
                // 发送失败时移除连接
                removeConnection(userId);
                scheduler.shutdown();
            }
        }, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);

        heartbeatTimers.put(userId, future);
        scheduler.shutdown();
    }

    // 发送单条数据
    public static void sendMessage(String userId, String message, SSEMsgType msgType) {
        if (CollectionUtils.isEmpty(seeClient)) {
            return;
        }
        if (seeClient.containsKey(userId)) {
            SseEmitter sseEmitter = seeClient.get(userId);
            sendEmitterMessage(sseEmitter, userId, message, msgType);
        }
    }

    // 发送消息给所有人
    public static void sendMessageToAllUsers(String message) {
        if (CollectionUtils.isEmpty(seeClient)) {
            return;
        }
        seeClient.forEach((userId, sseEmitter) -> {
            sendEmitterMessage(sseEmitter, userId, message, SSEMsgType.MESSAGE);
        });
    }

    private static void sendEmitterMessage(SseEmitter sseEmitter, String userId, String message, SSEMsgType msgType) {
        try {
            SseEmitter.SseEventBuilder msg = SseEmitter.event()
                    .id(userId)
                    .name(msgType.type)
                    .data(message);
            sseEmitter.send(msg);
        } catch (IOException e) {
            log.error("用户{}的消息推送发生异常!", userId, e);
            removeConnection(userId);
        }
    }

    private static Runnable timeoutCallback(String userId) {
        return () -> {
            log.info("SSE连接超时，用户id为:{}", userId);
            removeConnection(userId);
        };
    }

    private static Consumer<Throwable> errorCallBack(String userId) {
        return throwable -> {
            log.error("SSE连接发生错误，用户id为:{}", userId, throwable);
            removeConnection(userId);
        };
    }

    private static Runnable completionCallback(String userId) {
        return () -> {
            log.info("SSE连接完成并结束，用户id为:{}", userId);
            removeConnection(userId);
        };
    }

    // 从整个sse服务中移除用户连接
    public static void removeConnection(String userId) {
        // 取消心跳定时器
        ScheduledFuture<?> future = heartbeatTimers.remove(userId);
        if (future != null) {
            future.cancel(true);
        }

        seeClient.remove(userId);
        log.info("sse连接被移除，移除的用户id为{}", userId);
        onlineCounts.decrementAndGet();
    }

    // 主动切断连接
    public static void stopServer(String userId) {
        if (CollectionUtils.isEmpty(seeClient)) {
            return;
        }
        SseEmitter sseEmitter = seeClient.get(userId);
        if (sseEmitter != null) {
            sseEmitter.complete();
            removeConnection(userId);
            log.info("连接关闭成功，被关闭的用户为{}", userId);
        } else {
            log.warn("当前连接无需关闭，请不要重复操作");
        }
    }

    // 获取当前在线人数
    public static int getOnlineCount() {
        return onlineCounts.intValue();
    }
}
