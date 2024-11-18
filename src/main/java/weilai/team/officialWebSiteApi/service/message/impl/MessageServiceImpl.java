package weilai.team.officialWebSiteApi.service.message.impl;


import weilai.team.officialWebSiteApi.entity.message.DTO.MessageDTO;
import weilai.team.officialWebSiteApi.mapper.message.MessageMapper;
import weilai.team.officialWebSiteApi.service.message.MessageService;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static weilai.team.officialWebSiteApi.util.Values.REDIS_COMMENT_PREFIX;

/**
* @author someo
* @description 针对表【message(消息表)】的数据库操作Service实现
* @createDate 2024-11-10 10:28:21
*/
@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private UserUtil userUtil;

    @Resource
    private RedisUtil redisUtil;


    @Override
    public ResponseResult<?> getCommentInfo(int page,int size,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        String setName=REDIS_COMMENT_PREFIX+receiverId;
        List<MessageDTO> messageDTOS=redisUtil.getMessageFromRedis(setName,page,size);
        if(messageDTOS.size()<size){

        }
        return ResponseResult.OK.put(messageDTOS);
    }

    @Override
    public ResponseResult<?> getMessageInfoFromMysql(int messageType, int page, int size, HttpServletRequest request) {
        return null;
    }

    @Override
    public ResponseResult<?> getLikeOrCollectInfo(int page,int size,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        String setName=REDIS_COMMENT_PREFIX+receiverId;
        List<MessageDTO> messageDTOS=redisUtil.getMessageFromRedis(setName,page,size);
        return ResponseResult.OK.put(messageDTOS);
    }



    @Override
    public ResponseResult<?> getUnReadCommentCount(HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        int count=messageMapper.getNotReadCommentCountByReceiverId(receiverId);
        return ResponseResult.OK.put(count);
    }

    @Override
    public ResponseResult<?> markUnreadCommentsAsRead(HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        messageMapper.markUnreadCommentsAsRead(receiverId);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> softDeleteAllComments(HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        messageMapper.softDeleteAllComments(receiverId);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> softDeleteMessageByMessageId(Long messageId,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        //判断是否有权删除
        if(receiverId==messageMapper.getReceiverIdByMessageId(messageId))
        {
            messageMapper.softDeleteMessageByMessageId(messageId);
            return ResponseResult.OK;
        }
        return ResponseResult.NO_PERMISSION;
    }



}




