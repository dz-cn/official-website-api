package weilai.team.officialWebSiteApi.service.post.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.service.message.sendMessage.MessageProducer;
import weilai.team.officialWebSiteApi.service.post.UserCollectService;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.task.PostTask;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;
import weilai.team.officialWebSiteApi.util.Values;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
* @author 杜昱徵
* @description 针对表【user_collect(用户的收藏[贴子])】的数据库操作Service实现
* @createDate 2024-11-13 16:30:33
*/
@Service
public class UserCollectServiceImpl extends ServiceImpl<UserCollectMapper, UserCollect>
    implements UserCollectService{
    @Resource
    private PostMapper postMapper;
    @Resource
    private UserCollectMapper userCollectMapper;
    @Resource
    private UserUtil userUtil;
    @Resource
    private PostTask postTask;
    @Resource
    private MessageProducer messageProducer;
    @Resource
    private RedisUtil redisUtil;
    /**
     * 收藏帖子
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> collect(Long id, HttpServletRequest request) {
        String cacheKey = Values.IS_COLLECT__KEY + id + ":" + userUtil.getUserInfo(request).getId();
        int row=0;
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //如果存在该键值对，则删除来更新
        if(redisUtil.isExist(Values.COLLECT_COUNT_KEY+id)){
            redisUtil.deleteRedis(Values.COLLECT_COUNT_KEY+id);
        }
        if (redisUtil.isExist(cacheKey)){
            redisUtil.deleteRedis(cacheKey);
        }
        Post post = postMapper.selectPostById(id);
        //如果查询不到该帖子则返回帖子不存在
        if (post==null){
            return ResponseResult.POST_ID_ISNULL;
        }
        String key = Values.USER_COLLECT_PREFIX + userInfo.getId();
        if (redisUtil.isExist(key)){
           redisUtil.deleteRedis(key);
        }
        Integer flag = userCollectMapper.getFlagByPostId(id, userInfo.getId());
        //未收藏
        if (flag!=null&&flag==1){
            Message message = new Message(userInfo.getId(), post.getUserId(), id,2, null);
            messageProducer.sendToUser(message,request);
            return userCollectMapper.addCollect(userInfo.getId(), id)>0?ResponseResult.COLLECTION_SUCCESS:ResponseResult.COLLECTION_FAIL;
        }
        //已收藏
        if(flag!=null&&flag==0){
           return userCollectMapper.deleteByPostId(userInfo.getId(), id)?ResponseResult.DELETE_COLLECTION_SUCCESS:ResponseResult.DELETE_COLLECTION_FAIL;
        }else{
            //未收藏
            //创建一个userCollect对象
        UserCollect userCollect = new UserCollect();
        //放入收藏的帖子的id
        userCollect.setCollectPost(id);
        //放入当前时间
        userCollect.setCollectTime(new Date());
        //放入点赞的用户的id
        userCollect.setUserId(userInfo.getId());
        row = userCollectMapper.insert(userCollect);
        Message message = new Message(userInfo.getId(), post.getUserId(), id,2, null);
        messageProducer.sendToUser(message,request);
        }
        if (row >0){
             //调用定时任务跟新数据库和redis
            postTask.task();
        }
        return row>0?ResponseResult.COLLECTION_SUCCESS:ResponseResult.COLLECTION_FAIL;
    }
     /**
     * 判断是否收藏
     * @param id
     * @param request
     * @return
     */
    public Boolean isCollect(Long id,HttpServletRequest request){
         User userInfo = userUtil.getUserInfo(request);
        Integer flag = userCollectMapper.getFlagByPostId(id, userInfo.getId());
        //未点赞
        if (flag!=null&&flag==1){
            return false;
        }
        //已点赞
        if(flag!=null&&flag==0){
            return true;
        }else{
            //未点赞
            return false;
        }
    }
}




