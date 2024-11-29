package weilai.team.officialWebSiteApi.service.message.sendMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageVO;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;
import weilai.team.officialWebSiteApi.util.WebUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseService {

    @Resource
    UserUtil userUtil;

    private final Map<Long, SseEmitter> userEmitters = new ConcurrentHashMap<>();
    /**
     * 添加连接的客户端
     * @param request
     * @return
     */
    public SseEmitter addClient(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("text/event-stream");
        log.info("设置响应类型为 text/event-stream");

        Long userId = userUtil.getUserInfo(request).getId();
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
            }
        }
    }

    /**
     *  向所有客户端发送消息
     * @param messageNoticeDTO 公告信息
     */
    public void sendToAll(MessageNoticeDTO messageNoticeDTO) {
        //循环遍历每个在线用户
        for (Map.Entry<Long, SseEmitter> entry : userEmitters.entrySet()) {
            try {
                entry.getValue().send(messageNoticeDTO);
            } catch (IOException e) {
                userEmitters.remove(entry.getKey());
            }
        }
    }
}
