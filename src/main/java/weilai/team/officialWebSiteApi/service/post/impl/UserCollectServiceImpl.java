package weilai.team.officialWebSiteApi.service.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;
import weilai.team.officialWebSiteApi.service.post.UserCollectService;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import java.time.LocalDateTime;

/**
* @author 杜昱徵
* @description 针对表【user_collect(用户的收藏[贴子])】的数据库操作Service实现
* @createDate 2024-11-13 16:30:33
*/
@Service
public class UserCollectServiceImpl extends ServiceImpl<UserCollectMapper, UserCollect>
    implements UserCollectService{
    /**
     * 收藏帖子
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> collect(Long id) {
        //创建一个userCollect对象
        UserCollect userCollect = new UserCollect();
        //放入收藏的帖子的id
        userCollect.setCollectPost(id);
        //放入当前时间
        userCollect.setCollectTime(LocalDateTime.now());
        //
        return null;
    }
}




