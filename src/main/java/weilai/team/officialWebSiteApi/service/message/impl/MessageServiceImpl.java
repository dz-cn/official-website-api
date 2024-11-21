package weilai.team.officialWebSiteApi.service.message.impl;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.message.Pagination;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageVO;
import weilai.team.officialWebSiteApi.mapper.message.MessageMapper;
import weilai.team.officialWebSiteApi.service.message.MessageService;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static weilai.team.officialWebSiteApi.util.Values.*;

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
    public ResponseResult<?> getMessageInfoByType(int messageType, int page, int size, HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        String stringName;
        String setName;
        if(messageType==3){
            stringName=REDIS_ALL_COMMENT_COUNT_PREFIX+receiverId;
            setName=REDIS_COMMENT_PREFIX+receiverId;
        }else {
            stringName=REDIS_ALL_LIKE_OR_COLLECT_COUNT_PREFIX+receiverId;
            setName=REDIS_LIKE_OR_COLLECT_PREFIX+receiverId;
        }
        List<MessageVO> messageVOS =redisUtil.getMessageFromRedis(setName,page,size, MessageVO.class);

        //redis存储数据不够时
        if(messageVOS.size()<size){
            List<MessageVO> messageVOS1;
            MessageVO messageVO;
            int n=size-messageVOS.size();
            if((messageVO=redisUtil.getLastMessageFromRedis(setName,MessageVO.class))!=null){
                messageVOS1=messageMapper.getMessageFromTimeStamp(receiverId,messageType,n,messageVO.getCreatedAt());
            }else {
                Page<MessageVO> pageInfo=new Page<>(page,size);
                messageVOS1=messageMapper.selectMessageByReceiverId(pageInfo,receiverId,messageType);
            }
            messageVOS.addAll(messageVOS1);
        }

        int totalCount= redisUtil.getMessageCount(stringName);
        int totalPage = (totalCount + size - 1) / size;
        int totalSize= messageVOS.size();
        // 将分页信息封装到一个Pagination对象中
        Pagination pagination = new Pagination(page, totalSize, totalCount, totalPage);

        // 返回包含消息数据和分页信息的ResponseResult
        return ResponseResult.OK.put(pagination).put(messageVOS) ; // 返回消息列表
    }

    @Override
    public ResponseResult<?> getNotReadCountByMessageType(int messageType,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        //从缓存中获取
        String stringName;
        if(messageType==3){
            stringName=REDIS_NOT_READ_COMMENT_COUNT_PREFIX+receiverId;
        }else {
            stringName=REDIS_NOT_READ_LIKE_OR_COLLECT_COUNT_PREFIX+receiverId;
        }
        int count= redisUtil.getMessageCount(stringName);
        return ResponseResult.OK.put(count);
    }

    @Override
    public ResponseResult<?> markUnreadAsReadByMessageType(int messageType,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        //先将redis中的未读消息数量改为0
        String stringName;
        if(messageType==3){
            stringName=REDIS_NOT_READ_COMMENT_COUNT_PREFIX+receiverId;
        }else {
            stringName=REDIS_NOT_READ_LIKE_OR_COLLECT_COUNT_PREFIX+receiverId;
        }
        redisUtil.markMessageAsRead(stringName);
        messageMapper.markUnreadMessagesAsReadByMessageType(receiverId,messageType);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteAllMessages(int messageType,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        String ZSetName1;
        if(messageType==3){
            ZSetName1=REDIS_COMMENT_PREFIX+receiverId;
        }else {
            ZSetName1=REDIS_LIKE_OR_COLLECT_PREFIX+receiverId;
        }
        //删除redis缓存中的数据
        redisUtil.deleteAllMessageFromRedis(ZSetName1);
        messageMapper.deleteAllMessagesByMessageType(receiverId,messageType);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteMessageByMessageId(Long messageId,HttpServletRequest request) {
        Long receiverId=userUtil.getUserInfo(request).getId();
        //先判断是否存在
        Message message =messageMapper.selectMessageByMessageId(messageId);

        if(message !=null){
            //判断是否有权删除
            if(receiverId== message.getMessageId())
            {

                String ZSetName;
                if(message.getMessageType()==3){
                    ZSetName=REDIS_COMMENT_PREFIX+receiverId;
                }else {
                    ZSetName=REDIS_LIKE_OR_COLLECT_PREFIX+receiverId;
                }
                //先删除redis中缓存信息
                redisUtil.deleteOneMessage(ZSetName, messageId);
                //再删除数据库中的信息
                messageMapper.deleteMessageByMessageId(messageId);
                return ResponseResult.OK;
            }
            return ResponseResult.NO_PERMISSION;
        }
        return ResponseResult.NOT_FOUND_MESSAGE;
    }




}




