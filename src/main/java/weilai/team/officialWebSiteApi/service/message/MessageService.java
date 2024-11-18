package weilai.team.officialWebSiteApi.service.message;


import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletRequest;

/**
* @author someo
* @description 针对表【message(消息表)】的数据库操作Service
* @createDate 2024-11-10 10:28:21
*/
public interface MessageService {

    /**
     * 根据接收用户ID来查找评论消息
     * @param request
     * @return
     */
    ResponseResult<?> getCommentInfo(int page,int size,HttpServletRequest request);

    ResponseResult<?> getMessageInfoFromMysql(int messageType,int page,int size,HttpServletRequest request);

    /**
     * 获取未读评论数量
     * @param request
     * @return
     */
    ResponseResult<?> getUnReadCommentCount(HttpServletRequest request);

    /**
     * 将所有未读评论标记已读
     * @param request
     * @return
     */
    ResponseResult<?> markUnreadCommentsAsRead(HttpServletRequest request);

    /**
     * 软删除该用户所有评论
     * @param request
     * @return
     */
    ResponseResult<?> softDeleteAllComments(HttpServletRequest request);

    /**
     * 根据消息ID软删除一条信息
     * @param request
     * @return
     */
    ResponseResult<?> softDeleteMessageByMessageId(Long MessageId,HttpServletRequest request);


    ResponseResult<?> getLikeOrCollectInfo(int page,int size,HttpServletRequest request);




}
