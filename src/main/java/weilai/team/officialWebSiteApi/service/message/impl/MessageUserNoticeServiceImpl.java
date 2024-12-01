package weilai.team.officialWebSiteApi.service.message.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;
import weilai.team.officialWebSiteApi.entity.message.Pagination;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageNoticeVO;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.mapper.message.MessageUserNoticeMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostImagesMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.service.message.MessageUserNoticeService;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.service.post.PostService;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static weilai.team.officialWebSiteApi.util.Values.*;

/**
* @author someo
* @description 针对表【message_user(公告-用户表)】的数据库操作Service实现
* @createDate 2024-11-18 17:40:43
*/
@Service
public class MessageUserNoticeServiceImpl implements MessageUserNoticeService {

    @Resource
    RedisUtil redisUtil;

    @Resource
    UserUtil userUtil;

    @Resource
    PostService postService;

    @Resource
    PostImagesMapper postImagesMapper;

    @Resource
    PostMapper postMapper;

    @Resource
    MessageUserNoticeMapper messageUserNoticeMapper;

    @Override
    public ResponseResult<?> getNotice(int page, int size, HttpServletRequest request) {
        String ZSetName=REDIS_ALL_NOTICE;
        String stringName=REDIS_NOTICE_COUNT;
        List<MessageNoticeVO> messageNoticeVOS=redisUtil.getNoticeFromRedis(ZSetName,page,size,request);
        if(messageNoticeVOS.size()<size){
            List<MessageNoticeVO> messageNoticeVOS1;
            MessageNoticeDTO messageNoticeDTO;
            int n=size-messageNoticeVOS.size();
            if((messageNoticeDTO=redisUtil.getLastMessageFromRedis(ZSetName, MessageNoticeDTO.class))!=null){
                messageNoticeVOS1=messageUserNoticeMapper.selectNoticeFromTimeStamp(n,messageNoticeDTO.getCreateAt());
                System.out.println("1111111111");
            }else {
                Page<MessageNoticeVO> pageInfo=new Page<>();
                messageNoticeVOS1=messageUserNoticeMapper.selectNoticeByPageInfo(pageInfo);
                System.out.println("2222222222");
            }
            for (MessageNoticeVO messageNoticeVO : messageNoticeVOS1) {
               messageNoticeVO.setNoticeUrls(postImagesMapper.getImagesByPostId(messageNoticeVO.getNoticeId()));
            }
            messageNoticeVOS.addAll(messageNoticeVOS1);
        }
        int totalCount= redisUtil.getMessageCount(stringName);
        int totalPage = (totalCount + size - 1) / size;
        int totalSize= messageNoticeVOS.size();
        // 将分页信息封装到一个Pagination对象中
        Pagination pagination = new Pagination(page, totalSize, totalCount, totalPage);
        Map<String,Object> map =new HashMap<>();
        map.put("PageInfo",pagination);
        map.put("AllMessages",messageNoticeVOS);
        // 返回包含消息数据和分页信息的ResponseResult
        return ResponseResult.OK.put(map) ; // 返回消息列表
    }

    @Override
    public ResponseResult<?> markUnReadNoticeAsRead(Long noticeId, HttpServletRequest request) {
        Post post = postMapper.selectPostById(noticeId);
        if (post==null){
            return ResponseResult.POST_ID_ISNULL;
        }
        Long userId=userUtil.getUserInfo(request).getId();
        //存储到mysql
        messageUserNoticeMapper.markUnReadAsRead(userId,noticeId);
        //缓存到redis
        String setName=REDIS_NOTICE_USER_PREFIX+noticeId;
        redisUtil.setRedisSetWithOutTime(setName,userId);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> markAllUnReadNoticeAsRead(HttpServletRequest request) {
        Long userId=userUtil.getUserInfo(request).getId();
        //存储到mysql
        List<Long> unReadNoticeIds=messageUserNoticeMapper.getUnreadNoticeIds(userId);
        messageUserNoticeMapper.markAllUnReadAsRead(userId);
        //缓存到redis
        String setName;
        for (Long unReadNoticeId : unReadNoticeIds) {
            setName=REDIS_NOTICE_USER_PREFIX+unReadNoticeId;
            redisUtil.setRedisSetWithOutTime(setName,userId);
        }
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteNotice(Long noticeId, HttpServletRequest request) {
        Post post = postMapper.selectPostById(noticeId);
        if (post==null){
            return ResponseResult.POST_ID_ISNULL;
        }
        //删除缓存
        String ZSetName=REDIS_ALL_NOTICE;
        String setName=REDIS_NOTICE_USER_PREFIX+noticeId;
        redisUtil.deleteOneMessage(ZSetName,noticeId);
        redisUtil.deleteUserNoticeInfo(setName);
        //软删除mysql中记录
        postService.deletePostById(noticeId,request);
        messageUserNoticeMapper.deleteNotice(noticeId);
        return ResponseResult.OK;
    }


}




