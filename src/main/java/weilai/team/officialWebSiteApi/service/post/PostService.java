package weilai.team.officialWebSiteApi.service.post;


import com.baomidou.mybatisplus.extension.service.IService;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletRequest;

/**
* @author 杜昱徵
* @description 针对表【post(用户发的贴子内容)】的数据库操作Service
* @createDate 2024-11-11 17:01:02
*/
public interface PostService extends IService<Post> {
    /**
     * 发布帖子
     * @param postDto
     */
    ResponseResult<?> put(PostDto postDto, HttpServletRequest request);

    /**
     * 软删除帖子
     * @param id
     */
    ResponseResult<?> deletePostById(Long id,HttpServletRequest request);

    /**
     * 查看帖子的详细信息
     * @param id
     * @return
     */
    ResponseResult<?> getOnePost(Long id);

    /**
     * 根据id修改帖子
     * @param postDto
     */
    ResponseResult<?> updatePostById(UpdatePostDto postDto,HttpServletRequest request);

    /**
     * 分页条件查询帖子
     * @param pageQueryDto
     */
    ResponseResult<?> pageQuery(PageQueryDto pageQueryDto);
    /**
     * 对帖子进行点赞
     * @param id
     */
    ResponseResult<?> like(Long id,HttpServletRequest request);

    /**
     * 取消点赞
     * @param id
     * @return
     */
    ResponseResult<?> unLike(Long id,HttpServletRequest request);
}
