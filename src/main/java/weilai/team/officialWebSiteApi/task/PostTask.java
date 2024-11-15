package weilai.team.officialWebSiteApi.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import weilai.team.officialWebSiteApi.service.post.PostService;
import weilai.team.officialWebSiteApi.util.RedisUtil;

import javax.annotation.Resource;

@Component
public class PostTask {
    @Resource
    private PostService postService;
    @Resource
    private RedisUtil redisUtil;
    @Scheduled(cron = "0 0 0 * * ?")//每天0点执行
    public void task(){
        //每天凌晨删除所有的帖子有关的redis缓存并将缓存的内容更新到数据库中
//        redisUtil.deleteRedis()
    }
}
