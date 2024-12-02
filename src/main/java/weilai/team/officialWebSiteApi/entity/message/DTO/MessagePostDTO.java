package weilai.team.officialWebSiteApi.entity.message.DTO;

import java.util.Date;

public class MessagePostDTO {

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 发送者用户ID
     */
    private Long senderId;

    /**
     * 帖子标题
     */
    private String postTitle;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息发送时间
     */
    private Date createdAt;

    /**
     * 信息类型
     */
    private Integer messageType;



}
