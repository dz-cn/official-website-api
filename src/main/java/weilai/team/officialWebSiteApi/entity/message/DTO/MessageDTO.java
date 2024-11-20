package weilai.team.officialWebSiteApi.entity.message.DTO;

import lombok.Data;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;

import java.util.Date;

@Data
public class MessageDTO {

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 发送者用户ID
     */
    private Long senderId;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息发送时间
     */
    private Date createdAt;




    public MessageDTO(Message message){
        this.content=message.getContent();
        this.senderId=message.getSenderId();
        this.createdAt=message.getCreatedAt();
        this.postId=message.getPostId();
        this.messageId=message.getMessageId();
    }

    public MessageDTO(){

    }


}
