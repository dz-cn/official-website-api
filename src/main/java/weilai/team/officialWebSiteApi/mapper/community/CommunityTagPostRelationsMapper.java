package weilai.team.officialWebSiteApi.mapper.community;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTagPostRelations;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author Administrator
* @description 针对表【community_tag_post_relations】的数据库操作Mapper
* @createDate 2024-11-10 09:36:47
* @Entity weilai.team.officialWebSiteApi.entity.community.DO.CommunityTagPostRelations
*/
public interface CommunityTagPostRelationsMapper extends BaseMapper<CommunityTagPostRelations> {
//@Mapper
    void addPostTag(@Param("postId") Integer postId,@Param("tid") Long tid);

    void deleteByPostIdAndTid(@Param("tid")Long tid, @Param("postId")Integer postId);

    List<Long> findTagIds(@Param("postId")Long postId);
}




