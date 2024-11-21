package weilai.team.officialWebSiteApi.mapper.post;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.post.DO.PostImages;

import java.util.List;

/**
* @author 35543
* @description 针对表【post_images(贴子的图片路径)】的数据库操作Mapper
* @createDate 2024-11-11 17:01:02
* @Entity weilai.team.officialWebSiteApi.entity.post.Do.PostImages
*/
@Mapper
public interface PostImagesMapper extends BaseMapper<PostImages> {
    /**
     * 根据帖子id查询图片
     * @param postId
     */
    List<String> getImagesByPostId(Long postId);

    /**
     * 根据帖子id删除图片
     * @param postId
     */
    int deleteImagesByPostId(Long postId);

    /**
     * 恢复图片
     * @param id
     */
    int recoverImagesByPostId(Long postId);
}




