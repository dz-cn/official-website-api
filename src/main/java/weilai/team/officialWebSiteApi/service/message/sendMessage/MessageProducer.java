package weilai.team.officialWebSiteApi.service.message.sendMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.config.message.RabbitMQConfig;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageDTO;
import weilai.team.officialWebSiteApi.mapper.message.MessageMapper;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;

import static weilai.team.officialWebSiteApi.util.Values.*;

@Slf4j
@Service
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    @Resource
    RedisUtil redisUtil;

    @Resource
    MessageMapper messageMapper;

    @Autowired
    public MessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * 给某个用户发送信息
     * @param message
     */
    public ResponseResult<?> sendToUser(Message message) {
        int type=message.getMessageType();
        //插入mysql数据库
        int n=messageMapper.insert(message);
        MessageDTO messageDTO=new MessageDTO(message);
        String ZSetName ="";
        switch (type){
            case 1:
            case 2:
                ZSetName =REDIS_LIKE_OR_COLLECT_PREFIX+message.getReceiverId();
                break;
            case 3:
                //插入redis
                ZSetName =REDIS_COMMENT_PREFIX+message.getReceiverId();
                break;

        }
        boolean a= redisUtil.setRedisZSetWithOutTime(ZSetName,messageDTO,MESSAGE_OUT_TIME);
        if(n==1 && a){
            rabbitTemplate.convertAndSend(RabbitMQConfig.USER_EXCHANGE_NAME, "user", message);
            return ResponseResult.OK;
        }else {
            return ResponseResult.FAILED_TO_SEND;
        }

    }

    /**
     * 发送公告
     * @param message
     */
//    public void sendToAll(Message message){
//        rabbitTemplate.convertAndSend(RabbitMQConfig.ANNO_EXCHANGE_NAME, "", message);
//    }
}