package weilai.team.officialWebSiteApi.controller.community;

import io.swagger.annotations.ApiParam;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.service.community.CommunityTagPostRelationsService;
import weilai.team.officialWebSiteApi.service.community.CommunityTagService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * className tagController
 *
 * @Author yrx
 * @Description //TODO 标签功能的实现
 */
@RestController
@RequestMapping("community_tag")
//@CrossOrigin
public class tagController {
    @Resource
    CommunityTagService communityTagService;
    @Resource
    CommunityTagPostRelationsService communityTagPostRelationsService;

    /**
     * 根据帖子的id给帖子添加标签
     * @param PostId
     * @param TagNames
     * @return
     */
    @PostMapping("addTagById")
    public ResponseResult addTagById(Integer PostId, @RequestParam String[]TagNames ){
ResponseResult result=communityTagPostRelationsService.addTagById(PostId,TagNames);
    return result;
}


}
