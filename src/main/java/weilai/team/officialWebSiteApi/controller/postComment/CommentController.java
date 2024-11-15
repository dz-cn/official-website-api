package weilai.team.officialWebSiteApi.controller.postComment;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.postComment.DTO.ReplyCommentDTO;
import weilai.team.officialWebSiteApi.entity.postComment.DTO.WritePostCommentDTO;
import weilai.team.officialWebSiteApi.service.postComment.PostCommentService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * ClassName:CommentController
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 15:04
 */
@RestController
@Api(tags = "评论相关操作",description = " ")
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private PostCommentService  postCommentService;

    @PostMapping("/writePostComment")
    public ResponseResult<?> writePostComment(WritePostCommentDTO writePostCommentDTO,HttpServletRequest request){
        return postCommentService.writePostComment(writePostCommentDTO,request);
    }

    @PostMapping("/replyComment")
    public ResponseResult<?> replyComment(ReplyCommentDTO replyCommentDTO,HttpServletRequest request){
        return postCommentService.replyComment(replyCommentDTO,request);
    }

    @DeleteMapping("/deleteComment/{commentId}")
    @ApiImplicitParam(name = "commentId",value = "评论id[一级评论 > 0、多级评论 < 0]",required = true,dataType = "int")
    public ResponseResult<?> deleteComment(@PathVariable Integer commentId,HttpServletRequest request){
        return postCommentService.deleteComment(commentId,request);
    }
}
