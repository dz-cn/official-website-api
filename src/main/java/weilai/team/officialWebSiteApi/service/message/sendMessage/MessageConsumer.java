package weilai.team.officialWebSiteApi.service.message.sendMessage;

import com.alibaba.fastjson2.JSON;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageDTO;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;

import java.io.IOException;

@Slf4j
@Service
public class MessageConsumer {

    @Autowired
    SseService sseService;

    /**
     * 监听用户信息，将监听到的信息通过sse发送
     * @param messageDTOJson 信息
     */
    @RabbitListener(queues = "userQueue", ackMode = "MANUAL")
    public void receiveUserMessage(String messageDTOJson, @Header(AmqpHeaders.DELIVERY_TAG) long tag, Channel channel) throws IOException {
        try {
            log.info("监听到一条信息");
            MessageDTO messageDTO= JSON.parseObject(messageDTOJson,MessageDTO.class);
            sseService.sendToUser(messageDTO.getMessageVO(), messageDTO.getReceiverId());
            channel.basicAck(tag, false);  // 确认消息
        } catch (Exception e) {
            channel.basicNack(tag, false, true);  // 失败时重新投递消息
            log.error("消息处理失败", e);
        }
    }

    /**
     * 监听公告信息
     * @param messageNoticeDTOJson 公告信息
     */
    @RabbitListener(queues = "announcementQueue", ackMode = "MANUAL")
    public void receiveAnnouncementMessage(String messageNoticeDTOJson,
                                           @Header(AmqpHeaders.DELIVERY_TAG) long tag,
                                           Channel channel) throws IOException {
        try {
            log.info("监听到一条公告信息");
            MessageNoticeDTO messageNoticeDTO=JSON.parseObject(messageNoticeDTOJson, MessageNoticeDTO.class);
            // 发送公告信息
            sseService.sendToAll(messageNoticeDTO);
            // 确认消息
            channel.basicAck(tag, false);
        } catch (Exception e) {
            // 失败时重新投递消息
            channel.basicNack(tag, false, true);
            log.error("公告信息处理失败", e);
        }
    }
}