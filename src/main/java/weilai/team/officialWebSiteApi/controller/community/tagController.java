package weilai.team.officialWebSiteApi.controller.community;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.service.community.CommunityTagPostRelationsService;
import weilai.team.officialWebSiteApi.service.community.CommunityTagService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.MalformedParameterizedTypeException;
import java.util.Map;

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
    @Resource
    UserUtil userUtil;

    /**
     * 根据帖子的id给帖子添加标签
     * @param PostId
     * @param TagNames
     * @return
     */
    @PostMapping("/addTagById")
    public ResponseResult addTagById(Integer PostId, @RequestParam String[]TagNames ){
        ResponseResult result=communityTagPostRelationsService.addTagById(PostId,TagNames);
        return result;
}

    /**
     * 根据帖子的id和要删除的标签的名称来删除文章的标签
     * @param PostId
     * @param TagName
     * @return
     */
    @DeleteMapping("/deleteByIdAndTagName")
    public ResponseResult deleteByIdAndTagName(Integer PostId,String TagName){
        ResponseResult result=communityTagPostRelationsService.deleteByIdAndTagName(PostId,TagName);
        return result;
    }


@GetMapping("/recommend")
    public ResponseResult recommend(@RequestParam Long[] PostIds){
        ResponseResult result=communityTagPostRelationsService.recommendByUserId(PostIds);
        return result;
}

}
