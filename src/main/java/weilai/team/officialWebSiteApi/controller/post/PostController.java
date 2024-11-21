package weilai.team.officialWebSiteApi.controller.post;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.post.DTO.AdminPageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.service.post.PostService;
import weilai.team.officialWebSiteApi.service.post.UserCollectService;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.FileUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/post")
@Slf4j
@Api(tags = "帖子管理")
public class PostController {
    @Resource
    private PostService postService;
    @Resource
    private UserCollectService collectService;

    @ApiOperation("发表帖子")
    @PostMapping("/put")
    public ResponseResult<?> put(PostDto postDto, HttpServletRequest request) {
        log.info("发布帖子");
        return postService.put(postDto, request);
    }

    @ApiOperation("删除帖子")
    @PutMapping("/delete/{ids}")
    public ResponseResult<?> deleteById(@PathVariable List<Long> ids, HttpServletRequest request) {
        log.info("要删除帖子的id为：{}", ids);
        return postService.deletePostById(ids, request);
    }

    @ApiOperation("查询单个帖子的详细信息")
    @GetMapping("/selectOne/{id}")
    public ResponseResult<?> selectOne(@PathVariable Long id, HttpServletRequest request) {
        log.info("要查询帖子的id为：{}", id);
        return postService.getOnePost(id, request);
    }

    @ApiOperation("修改帖子")
    @PutMapping("/updatePost/{id}")
    public ResponseResult<?> updatePostById(@RequestBody UpdatePostDto postDto, HttpServletRequest request) {
        log.info("要修改帖子的id为：{}", postDto.getId());
        return postService.updatePostById(postDto, request);
    }

    @ApiOperation("分页条件查询帖子")
    @GetMapping("/selectAll")
    public ResponseResult<?> selectAll(PageQueryDto pageQueryDto, HttpServletRequest request) {
        log.info("分页条件查询帖子");
        return postService.pageQuery(pageQueryDto, request);
    }

    @ApiOperation("对帖子进行点赞")
    @PutMapping("/like/{id}")
    public ResponseResult<?> like(@PathVariable Long id, HttpServletRequest request) {
        log.info("对帖子点赞，帖子的id为：{}", id);
        return postService.like(id, request);
    }

    @ApiOperation("对帖子收藏")
    @PostMapping("/collect/{id}")
    public ResponseResult<?> collect(@PathVariable Long id, HttpServletRequest request) {
        log.info("收藏帖子，帖子的id为：{}", id);
        return collectService.collect(id, request);
    }

    @ApiOperation("用户自己所发的帖子列表")
    @GetMapping("/userPostList")
    public ResponseResult<?> userPostList(PageQueryDto pageQueryDto, HttpServletRequest request) {
        log.info("用户自己所发的帖子列表");
        return postService.userPostList(pageQueryDto, request);
    }

    @ApiOperation("查询后台帖子列表")
    @GetMapping("/adminPostList")
    public ResponseResult<?> userPostList(AdminPageQueryDto pageQueryDto,HttpServletRequest request) {
        log.info("查询后台帖子列表");
        return postService.adminPostList(pageQueryDto,request);
    }
}
