package weilai.team.officialWebSiteApi.service.message.sendMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageDTO;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;

@Slf4j
@Service
public class MessageConsumer {

    @Autowired
    SseService sseService;

    /**
     * 监听用户信息，将监听到的信息通过sse发送
     * @param messageDTO
     */
    @RabbitListener(queues = "user_queue")
    public void receiveUserMessage(MessageDTO messageDTO){
        sseService.sendToUser(messageDTO.getMessageVO(), messageDTO.getReceiverId());
    }

    /**
     * 监听公告信息
     * @param messageNoticeDTO 公告信息
     */
    @RabbitListener(queues = "announcement_queue")
    public void broadMessage(MessageNoticeDTO messageNoticeDTO){
        log.info("监听到一条公告信息");
        sseService.sendToAll(messageNoticeDTO);
    }

}