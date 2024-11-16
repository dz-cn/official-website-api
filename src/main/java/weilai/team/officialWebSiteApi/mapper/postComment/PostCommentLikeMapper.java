package weilai.team.officialWebSiteApi.mapper.postComment;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentLike;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 王科林
* @description 针对表【post_comment_like(评论的点赞)】的数据库操作Mapper
* @createDate 2024-11-15 22:19:08
* @Entity weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentLike
*/
public interface PostCommentLikeMapper extends BaseMapper<PostCommentLike> {

    /**
     * 根据用户id和评论id查询
     * @param likeUser 用户id
     * @param commentId 评论id
     * @return 查询结果
     */
    PostCommentLike selectAllByLikeUserAndCommentId(@Param("likeUser") Long likeUser, @Param("commentId") Long commentId);

    /**
     * 根据评论id删除
     * @param commentIdList 评论id
     * @return 删除结果
     */
    int deleteByCommentIdIn(@Param("commentIdList") Collection<Long> commentIdList);
}




