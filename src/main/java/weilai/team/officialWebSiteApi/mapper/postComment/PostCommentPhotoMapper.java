package weilai.team.officialWebSiteApi.mapper.postComment;
import java.util.Collection;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.injector.methods.UpdateById;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.postComment.DO.PostCommentPhoto;

/**
 * ClassName:PostCommentPhotoMapper
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 17:38
 */
@Mapper
public interface PostCommentPhotoMapper extends BaseMapper<PostCommentPhoto> {

    /**
     * 根据评论的id标记删除评论的图片
     * @param deleteFlag 1 标记删除 0 取消标记删除
     * @param commentIdList 评论的id
     * @return 影响的行数
     */
    int updateDeleteFlagByCommentIdIn(@Param("deleteFlag") Integer deleteFlag, @Param("commentIdList") Collection<Long> commentIdList);
}
