package weilai.team.officialWebSiteApi.service.postComment.impl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentAll;
import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentOne;
import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentPhoto;
import weilai.team.officialWebSiteApi.entity.postComment.DTO.ReplyCommentDTO;
import weilai.team.officialWebSiteApi.entity.postComment.DTO.WritePostCommentDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentAllMapper;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentOneMapper;
import weilai.team.officialWebSiteApi.service.postComment.PostCommentService;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentPhotoMapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
* @author 王科林
* @description 针对表【post_comment_photo(评论的图片)】的数据库操作Service实现
* @createDate 2024-11-15 15:10:38
*/
@Service
public class PostCommentServiceImpl implements PostCommentService {

    @Resource
    private UserUtil userUtil;

    @Resource
    private PostCommentOneMapper postCommentOneMapper;

    @Resource
    private PostCommentPhotoMapper postCommentPhotoMapper;

    @Resource
    private PostCommentAllMapper postCommentAllMapper;

    @Resource
    private FileService fileService;

    @Override
    @Transactional
    public ResponseResult<?> writePostComment(WritePostCommentDTO writePostCommentDTO, HttpServletRequest request) {
        Long userId = userUtil.getUserInfo(request).getId();

        // 1. 保存评论，并上传一级评论
        PostCommentOne comment = new PostCommentOne();
        comment.setCommentUser(userId); //设置用户
        comment.setCommentTime(new Date()); //设置时间
        comment.setPostId(writePostCommentDTO.getPostId()); //设置贴子id
        comment.setCommentTxt(writePostCommentDTO.getCommentTxt()); //设置评论内容
        int i1 = postCommentOneMapper.insert(comment);
        if(i1 <= 0){
            return ResponseResult.SERVICE_ERROR;
        }

        // 2. 保存图片,并上传图片
        List<MultipartFile> photoUrls = writePostCommentDTO.getPhotoUrls();
        if(photoUrls != null){
            for(MultipartFile url : photoUrls){
                PostCommentPhoto commentPhoto = new PostCommentPhoto();
                commentPhoto.setCommentId(comment.getId());
                String s = fileService.uploadFile(url, FileDirEnum.COMMENT);
                if(s == null){
                    return ResponseResult.SERVICE_ERROR;
                }
                commentPhoto.setPhotoUrl(s);
                int i2 = postCommentPhotoMapper.insert(commentPhoto);
                if(i2 <= 0){
                    return ResponseResult.SERVICE_ERROR;
                }
            }
        }

        return ResponseResult.OK;
    }

    @Override
    @Transactional
    public ResponseResult<?> replyComment(ReplyCommentDTO replyCommentDTO, HttpServletRequest request) {
        Long userId = userUtil.getUserInfo(request).getId();

        //创建多级评论的对象
        PostCommentAll commentAll = new PostCommentAll();
        commentAll.setCommentUser(userId); // 评论者id
        commentAll.setCommentTime(new Date()); // 评论时间
        commentAll.setCommentId(replyCommentDTO.getCommentId()); //一级评论id
        commentAll.setPointUser(replyCommentDTO.getUserId()); // @用户的id
        commentAll.setCommentTxt(replyCommentDTO.getCommentTxt()); //评论内容
        int i1 = postCommentAllMapper.insert(commentAll);
        if(i1 <= 0){
            return ResponseResult.SERVICE_ERROR;
        }

        //储存图片
        List<MultipartFile> photoUrls = replyCommentDTO.getPhotoUrls();
        if(photoUrls != null){
            for(MultipartFile url : photoUrls){
                PostCommentPhoto commentPhoto = new PostCommentPhoto();
                commentPhoto.setCommentId(commentAll.getId());
                String s = fileService.uploadFile(url, FileDirEnum.COMMENT);
                if(s == null){
                    return ResponseResult.SERVICE_ERROR;
                }
                commentPhoto.setPhotoUrl(s);
                int i2 = postCommentPhotoMapper.insert(commentPhoto);
                if(i2 <= 0){
                    return ResponseResult.SERVICE_ERROR;
                }
            }
        }

        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteComment(Integer commentId, HttpServletRequest request) {
        //获取当前登录用户id
        Long userId = userUtil.getUserInfo(request).getId();
        int i;
        if(commentId > 0){ //大于0，表示一级评论
            //如果当前登录用户id和评论用户id不一致，说明不是自己的评论
            Long commentUser = postCommentOneMapper.selectById(commentId).getCommentUser();
            if(!userId.equals(commentUser)){
                return ResponseResult.FORBIDDEN;
            }
            i = postCommentOneMapper.deleteById(commentId);
        } else { //小于0，表示多级评论
            //如果当前登录用户id和评论用户id不一致，说明不是自己的评论
            Long commentUser = postCommentAllMapper.selectById(-commentId).getCommentUser();
            if(!userId.equals(commentUser)){
                return ResponseResult.FORBIDDEN;
            }
            i = postCommentAllMapper.deleteById(-commentId);
        }
        return i <= 0 ? ResponseResult.NOT_FOUND : ResponseResult.OK;
    }
}




