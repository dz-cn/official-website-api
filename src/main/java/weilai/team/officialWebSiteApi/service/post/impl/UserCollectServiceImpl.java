package weilai.team.officialWebSiteApi.service.post.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;
import weilai.team.officialWebSiteApi.service.post.UserCollectService;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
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
    private UserCollectMapper userCollectMapper;
    @Resource
    private UserUtil userUtil;
    /**
     * 收藏帖子
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> collect(Long id, HttpServletRequest request) {
        int row=0;
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
       Integer flag = userCollectMapper.getFlagByPostId(id, userInfo.getId());
        //未点赞
        if (flag!=null&&flag==1){
            return userCollectMapper.addCollect(userInfo.getId(), id)?ResponseResult.COLLECTION_SUCCESS:ResponseResult.COLLECTION_FAIL;
        }
        //已点赞
        if(flag!=null&&flag==0){
           return userCollectMapper.deleteByPostId(userInfo.getId(), id)?ResponseResult.DELETE_COLLECTION_SUCCESS:ResponseResult.DELETE_COLLECTION_FAIL;
        }else{
            //未收藏
            //创建一个userCollect对象
        UserCollect userCollect = new UserCollect();
        //放入收藏的帖子的id
        userCollect.setCollectPost(id);
        //放入当前时间
        userCollect.setCollectTime(LocalDateTime.now());
        //放入点赞的用户的id
        userCollect.setUserId(userInfo.getId());
        row = userCollectMapper.insert(userCollect);
        }
        return row>0?ResponseResult.COLLECTION_SUCCESS:ResponseResult.COLLECTION_FAIL;
    }
     /**
     * 判断是否点赞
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




