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
     * @param PostId 帖子id
     * @param TagNames 标签名称
     * @return  添加标签成功的信息
     */
    @PostMapping("/addTagById")
    public ResponseResult<?> addTagById(Long PostId, @RequestParam String[]TagNames ){
        return communityTagPostRelationsService.addTagById(PostId,TagNames);
    }

    /**
     * 根据帖子的id和要删除的标签的名称来删除文章的标签
     * @param PostId  帖子id
     * @param TagName  标签名称
     * @return 删除成功的信息
     */
    @DeleteMapping("/deleteByIdAndTagName")
    public ResponseResult<?> deleteByIdAndTagName(Long PostId,String TagName){
        return communityTagPostRelationsService.deleteByIdAndTagName(PostId,TagName);
    }

    /**
     * 根据用户使用过的标签进行推荐
     * @return  推荐的标签
     */
    @GetMapping("/recommend")
    public ResponseResult<?> recommend(HttpServletRequest request){
        User userInfo =userUtil.getUserInfo(request);
        if (userInfo!=null) {
            Long uid = userInfo.getId();
            return  communityTagPostRelationsService.recommendByUserId(uid);
        }else{
            return ResponseResult.Unauthorized;
        }

    }

    /**
     * 热门标签展示
     * @return 热门标签
     */
    @GetMapping("/hotTags")
    public ResponseResult<?> findHotTagsByTagUses(){
        return communityTagService.findHotTagsByTagUses();
    }
    /**
     * 标签的使用统计
     */
    @GetMapping("/UsageStatistics")
    public ResponseResult<?>UsageStatistics(){
        return communityTagService. getTagUsageStatistics();
    }

    /**
     * 标签的云展示
     */
    @GetMapping("/getTagNames")
    public ResponseResult<?>getTagNames(){
        return communityTagService.getAllTagNames();
    }

    /**
     * 关联帖子列表
     * @param TagName 标签名称
     * @return 使用该标签名称的所有帖子
     */
    @GetMapping("/relativePost")
    public ResponseResult<?>findPostByTagName(String TagName){
        return communityTagPostRelationsService.findPostByTagName(TagName);
    }

    /**
     * 标签筛选
     * @param str 匹配的字符串
     * @return
     */
    @GetMapping("/LabelFiltering")
    public ResponseResult<?>LabelFiltering(String str){
        return communityTagPostRelationsService.labelFiltering(str);
    }
}
