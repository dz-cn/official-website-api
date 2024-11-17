package weilai.team.officialWebSiteApi.mapper.message;

import org.springframework.data.repository.query.Param;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageDTO;

import java.util.List;

/**
* @author someo
* @description 针对表【message(消息表)】的数据库操作Mapper
* @createDate 2024-11-10 10:28:21
* @Entity weilai.team.officialWebSiteApi.entity.message.DO.message
*/
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 根据接收用户ID来查找评论消息
     * @param receiverId 接收信息用户ID
     * @return
     */
    List<MessageDTO> selectCommentByReceiverId(@Param("receiverId") Long receiverId);

    /**
     * 获取未读评论数量
     * @param receiverId 接收信息用户ID
     * @return
     */
    int getNotReadCommentCountByReceiverId(@Param("receiverId") Long receiverId);

    /**
     * 将所有未读评论标记已读
     * @param receiveId 接收信息用户ID
     */
    void markUnreadCommentsAsRead(@Param("receiverId")Long receiveId);

    /**
     * 软删除该用户所有评论
     * @param receiveId 接收信息用户ID
     */
    void softDeleteAllComments(@Param("receiverId")Long receiveId);

    /**
     * 根据消息ID软删除一条信息
     * @param MessageId
     */
    void softDeleteMessageByMessageId(@Param("messageId")Long MessageId);

    /**
     * 根据消息ID获取接收用户ID
     * @param MessageId
     * @return
     */
    Long getReceiverIdByMessageId(@Param("messageId")Long MessageId);

}




