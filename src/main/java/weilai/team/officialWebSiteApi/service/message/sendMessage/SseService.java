package weilai.team.officialWebSiteApi.service.message.sendMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageVO;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseService {

    @Resource
    UserUtil userUtil;

    private static final Map<Long, SseEmitter> userEmitters = new ConcurrentHashMap<>();
    /**
     * 添加连接的客户端
     * @param userId 用户ID
     * @return
     */
    public SseEmitter addClient(Long userId) {
        log.info("--------------------");
//        response.reset();
//        response.setContentType("text/event-stream");
//        response.setCharacterEncoding("UTF-8");

        if(userEmitters.containsKey(userId)){
            SseEmitter sseEmitter =userEmitters.get(userId);
            userEmitters.remove(userId);
            sseEmitter.complete();
        }
        SseEmitter emitter = new SseEmitter(1000 * 60 * 30L); // 30分钟超时

        // 存储用户ID和Emitter的映射
        userEmitters.put(userId, emitter);

        // 注册完成和超时时的清理操作
        emitter.onCompletion(() -> userEmitters.remove(userId));
        emitter.onTimeout(() -> userEmitters.remove(userId));

        log.info("客户端连接成功，用户ID: " + userId);
        return emitter;
    }

    /**
     * 向指定用户发送消息
     * @param messageVO 信息
     * @param receiverId 接收者的ID
     */
    public void sendToUser(MessageVO messageVO, Long receiverId) {
        SseEmitter emitter = userEmitters.get(receiverId);
        if (emitter != null) {
            try {
                emitter.send(messageVO);  // 向指定的用户发送消息
            } catch (IOException e) {
                userEmitters.remove(receiverId);  // 如果发送失败，移除这个 emitter
                //关闭与客户端的连接
                emitter.complete();

            }
        }
    }

    /**
     *  向所有客户端发送消息
     * @param messageNoticeDTO 公告信息
     */
    public void sendToAll(MessageNoticeDTO messageNoticeDTO) {
        SseEmitter sseEmitter = null;
        //循环遍历每个在线用户
        for (Map.Entry<Long, SseEmitter> entry : userEmitters.entrySet()) {

            try {
                sseEmitter=entry.getValue();
                sseEmitter.send(messageNoticeDTO);
            } catch (IOException e) {
                userEmitters.remove(entry.getKey());
                //关闭与客户端的连接
                sseEmitter.complete();
            }
        }
    }
}
