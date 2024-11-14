package weilai.team.officialWebSiteApi.service.message;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.config.message.RabbitMQConfig;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.message.DO.MessageType;

@Slf4j
@Service
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public MessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(Message message) {
        if (message.getMessageType() == 1) {
            rabbitTemplate.convertAndSend(RabbitMQConfig.ANNO_EXCHANGE_NAME, "announcement", message);
        } else {
            rabbitTemplate.convertAndSend(RabbitMQConfig.USER_EXCHANGE_NAME, "user", message);
        }
    }

    public void sendToAll(String message){
        log.info("公告");
        rabbitTemplate.convertAndSend(RabbitMQConfig.ANNO_EXCHANGE_NAME, "", message);
        log.info("aaaaaa");
    }
}