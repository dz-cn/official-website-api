package weilai.team.officialWebSiteApi.mapper.post;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.VO.AdminPostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PagePostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.UserPostVo;

import java.time.LocalDateTime;
import java.util.List;

/**
* @author 35543
* @description 针对表【post(用户发的贴子内容)】的数据库操作Mapper
* @createDate 2024-11-11 17:01:02
* @Entity weilai.team.officialWebSiteApi.entity.post.Do.Post
*/
@Mapper
public interface PostMapper extends BaseMapper<Post> {
    /**
     * 查询帖子的详细信息
     * @param id
     * @return
     */
    @Select("select user_id,view_count,post_time,title,post_txt from post where id=#{id} and delete_flag=0 ")
    PostVo getById(Long id);

    /**
     * 分页条件查询帖子
     * @param
     * @return
     */
    List<PagePostVo> selectUsersByConditions(Page page, String title, LocalDateTime startTime, LocalDateTime endTime, Integer type);
    /**
     * 查询帖子总数
     * @param pageQueryDto
     * @return
     */
    int countUsersByConditions(PageQueryDto pageQueryDto);

    /**
     * 修改访问量
     * @param viewCount
     * @param id
     */
    void updateViewCountById(Integer viewCount, Long id);

    /**
     * 查询帖子全部信息
     * @param id
     * @return
     */
    @Select("select * from post where id=#{id} and delete_flag=0")
    Post selectPostById(Long id);



    /**
     * 根据用户id查询用户曾发过的帖子id
     * @param uid
     * @return
     */
    Long[] selectPostIdsByUid(@Param("uid") Long uid);

    /**
     * 根据帖子id查询帖子标题
     * @param postId
     * @return
     */
    @Select("select title from post where id=#{postId}")
    String selectPostTitle(Long postId);
    /**
     * 查询用户发帖列表
     */

    List<UserPostVo> selectUserPostList(Page page, Long userId,String title, LocalDateTime startTime, LocalDateTime endTime, Integer type);

    /**
     * 分页查询所有列表
     * @param page
     * @param title
     * @param startTime
     * @param endTime
     * @param type
     * @param name
     * @param deleteFlag
     * @return
     */
    List<AdminPostVo> selectAdminPostList(Page page, String title, LocalDateTime startTime, LocalDateTime endTime, Integer type,String name,Integer deleteFlag);
}




