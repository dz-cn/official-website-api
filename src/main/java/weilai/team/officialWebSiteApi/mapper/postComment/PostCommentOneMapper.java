package weilai.team.officialWebSiteApi.mapper.postComment;
import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentOne;
import weilai.team.officialWebSiteApi.entity.postComment.VO.CommentOneVO;

/**
 * ClassName:PostCommentOneMapper
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 17:37
 */
@Mapper
public interface PostCommentOneMapper extends BaseMapper<PostCommentOne> {

    /**
     * 根据贴子的id获取该帖子的一级评论
     * @param postId 贴子的id
     * @param userId 当前用户的id
     * @return 该贴子的一级评论
     */
    List<CommentOneVO> selectAllByPostId(Page<CommentOneVO> pageInfo,@Param("postId") Long postId, @Param("userId") Long userId);

    /**
     * 查询评论数量
     * @param id
     * @return
     */
    Integer selectCountByPostId(Long id);

    /**
     * 查询一级评论的贴子id
     * @param commentId
     */
    Integer selectPostId(Long commentId);
}
