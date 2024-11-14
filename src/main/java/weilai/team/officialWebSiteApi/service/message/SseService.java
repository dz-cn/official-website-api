package weilai.team.officialWebSiteApi.service.message;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseService {

    private final Map<Long, SseEmitter> userEmitters = new ConcurrentHashMap<>();

    // 添加连接的客户端
    public SseEmitter addClient(Long userId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);  // 不设置超时
        userEmitters.put(userId,emitter);
        emitter.onCompletion(() -> userEmitters.remove(emitter));
        emitter.onTimeout(() -> userEmitters.remove(emitter));


        return emitter;
    }

    // 向指定用户发送消息
    public void sendToUser(Message message) {
        Long receiverId =message.getReceiverId();
        SseEmitter emitter = userEmitters.get(receiverId);
        if (emitter != null) {
            try {
                log.info("监听到一个向特定用户发的信息");
                emitter.send(message);  // 向指定的用户发送消息
            } catch (IOException e) {
                log.error("Failed to send message to user " + receiverId, e);
                userEmitters.remove(receiverId);  // 如果发送失败，移除这个 emitter
            }
        }
    }

    // 向所有客户端发送消息
    public void sendToAll(Message message) {
        for (Map.Entry<Long, SseEmitter> entry : userEmitters.entrySet()) {
            log.info("Sending broadcast message to all clients: " + message);
            try {
                entry.getValue().send(message);
            } catch (IOException e) {
                userEmitters.remove(entry.getKey());
            }
        }
    }

}
