package weilai.team.officialWebSiteApi.service.message.sendMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageVO;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;
import weilai.team.officialWebSiteApi.util.WebUtil;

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

    private final Map<Long, SseEmitter> userEmitters = new ConcurrentHashMap<>();

    /**
     * 添加连接的客户端
     * @param request
     * @return
     */
    public void addClient(HttpServletRequest request, HttpServletResponse response) {
        Long userId=userUtil.getUserInfo(request).getId();
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        userEmitters.put(userId,emitter);
        emitter.onCompletion(() -> userEmitters.remove(emitter));
        emitter.onTimeout(() -> userEmitters.remove(emitter));

        response.reset();
        response.setContentType("text/event-stream;charset=UTF-8");

        // 获取请求的来源（即前端的地址），并动态设置跨域允许的来源
        String origin = request.getHeader("Origin"); // 获取请求中的 Origin 头部
        if (origin != null) {
            response.setHeader("Access-Control-Allow-Origin", origin);  // 设置为请求的源
        }

//        // 设置允许跨域请求的域名，* 表示允许所有域名
//        response.setHeader("Access-Control-Allow-Origin", "*");
        // 设置允许的请求方法
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, PUT");
        // 设置允许的请求头
        response.setHeader("Access-Control-Allow-Headers", "*");
        // 是否允许发送 Cookie
        response.setHeader("Access-Control-Allow-Credentials", "true");
        // 预检请求的缓存时间（秒）
        response.setHeader("Access-Control-Max-Age", "3600");
//        WebUtil.sendResponse(response,emitter,"text/event-stream;charset=UTF-8");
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
