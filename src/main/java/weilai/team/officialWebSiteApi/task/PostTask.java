package weilai.team.officialWebSiteApi.task;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.service.post.PostService;
import weilai.team.officialWebSiteApi.util.RedisUtil;

import javax.annotation.Resource;

@Component
public class PostTask {
    @Resource
    private PostService postService;
    @Resource
    private PostMapper postMapper;
    @Resource
    private RedisUtil redisUtil;
    @Async
    @Scheduled(cron = "0 0 0 * * ?")//每天0点执行
    public void task(){
        //每天0点将redis中保存的浏览量保存到数据库中并删除redis
        postService.keyViewCountSet.forEach(key->{
            if (redisUtil.isExist(key)){
                   Integer viewCount = redisUtil.getRedisObject(key, Integer.class);
                Long postId = Long.parseLong(key.split(":")[2]);
                postMapper.updateViewCountById(viewCount,postId);
                redisUtil.deleteRedis(key);
            }
        });
        //每天0点将redis中保存的帖子对象删除
        postService.keyPostVoSet.forEach(key->{
            redisUtil.deleteRedis(key);
        });
    }
}
