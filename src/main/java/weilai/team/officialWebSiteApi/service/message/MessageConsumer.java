package weilai.team.officialWebSiteApi.service.message;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;

@Slf4j
@Service
public class MessageConsumer {

    @Autowired
    SseService sseService;

    @RabbitListener(queues = "user_queue")
    public void receiveUserMessage(Message message){
        sseService.sendToUser(message);
    }

    @RabbitListener(queues = "announcement_queue")
    public void broadMessage(Message message){
        log.info("监听到一条公告信息");
        sseService.sendToAll(message);
    }

}