package weilai.team.officialWebSiteApi.service.post;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.entity.post.DTO.AdminPageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
* @author 杜昱徵
* @description 针对表【post(用户发的贴子内容)】的数据库操作Service
* @createDate 2024-11-11 17:01:02
*/
public interface PostService extends IService<Post> {
  Set<String> keyPostVoSet=new HashSet<>();
  Set<String> keyViewCountSet=new HashSet<>();
    /**
     * 发布帖子
     * @param postDto
     */
    ResponseResult<?> put(PostDto postDto, HttpServletRequest request);

    /**
     * 软删除帖子
     * @param id
     */
    ResponseResult<?> deletePostByIds(List<Long> id,HttpServletRequest request);

    /**
     * 查看帖子的详细信息
     * @param id
     * @return
     */
    ResponseResult<?> getOnePost(Long id,HttpServletRequest request);

    /**
     * 根据id修改帖子
     * @param postDto
     */
    ResponseResult<?> updatePostById(UpdatePostDto postDto,HttpServletRequest request);

    /**
     * 分页条件查询帖子
     * @param pageQueryDto
     */
    ResponseResult<?> pageQuery(PageQueryDto pageQueryDto,HttpServletRequest request);
    /**
     * 对帖子进行点赞
     * @param id
     */
    ResponseResult<?> like(Long id,HttpServletRequest request);

  /**
   * 用户发布的帖子列表
   * @param request
   * @return
   */
    ResponseResult<?> userPostList(PageQueryDto postDto,HttpServletRequest request);

  /**
   * 查询后台帖子列表
   * @param request
   * @return
   */
    ResponseResult<?> adminPostList(AdminPageQueryDto pageQueryDto,HttpServletRequest request);

  /**
   * 删除单个帖子
   * @param id
   * @param request
   * @return
   */
  ResponseResult<?> deletePostById(Long id, HttpServletRequest request);
}
