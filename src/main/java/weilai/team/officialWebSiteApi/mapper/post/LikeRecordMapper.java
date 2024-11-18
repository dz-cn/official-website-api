package weilai.team.officialWebSiteApi.mapper.post;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import weilai.team.officialWebSiteApi.entity.post.DO.LikeRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author 35543
* @description 针对表【like_record】的数据库操作Mapper
* @createDate 2024-11-16 16:55:51
* @Entity weilai.team.officialWebSiteApi.entity.post.DO.LikeRecord
*/
@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {

    /**
     * 根据用户id和帖子id查询点赞记录
     * @param id
     * @param userId
     */
    Integer getFlagByPostId(Long id, Long userId);

    /**
     * 修改删除状态
     * @param userId
     * @param postId
     */
    @Update("update like_record set delete_flag=1 where post_id=#{postId} and user_id=#{userId}")
    Integer deleteByPostId(Long userId, Long postId);

    /**
     * 修改删除状态
     * @param postId
     * @param userId
     * @return
     */
    @Update("update like_record set delete_flag=0 where post_id=#{postId} and user_id=#{userId}")
    Integer addByPostId(Long userId, Long postId);

    /**
     * 查询点赞数
     * @param id
     */
    Integer selectCountByPostId(Long id);
}




