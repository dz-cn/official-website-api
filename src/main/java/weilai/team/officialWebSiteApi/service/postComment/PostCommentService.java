package weilai.team.officialWebSiteApi.service.postComment;

import weilai.team.officialWebSiteApi.entity.postComment.DTO.ReplyCommentDTO;
import weilai.team.officialWebSiteApi.entity.postComment.DTO.WritePostCommentDTO;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletRequest;

/**
* @author 王科林
* @description 针对表【post_comment_photo(评论的图片)】的数据库操作Service
* @createDate 2024-11-15 15:10:38
*/
public interface PostCommentService {

    /**
     * 一级评论
     * @param writePostCommentDTO 评论的信息
     * @param request 当前登录用户信息
     * @return 评论结果
     */
    ResponseResult<?> writePostComment(WritePostCommentDTO writePostCommentDTO, HttpServletRequest request);

    /**
     * 二级、多级评论
     * @param replyCommentDTO 回复信息
     * @param request 当前登录用户信息
     * @return 回复结果
     */
    ResponseResult<?> replyComment(ReplyCommentDTO replyCommentDTO, HttpServletRequest request);

    /**
     * 根据评论/回复的id删除评论/回复
     *
     * @param commentId 评论/回复的id
     * @param request 当前登录用户信息
     * @return 删除结果
     */
    ResponseResult<?> deleteComment(Integer commentId, HttpServletRequest request);
}
