package weilai.team.officialWebSiteApi.mapper.community;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author Administrator
* @description 针对表【community_tag】的数据库操作Mapper
* @createDate 2024-11-10 09:36:47
* @Entity weilai.team.officialWebSiteApi.entity.community.DO.CommunityTag
*/
public interface CommunityTagMapper extends BaseMapper<CommunityTag> {

//@Mapper
    CommunityTag findByName(@Param("tagName") String tagName);

    void updateByName(@Param("tagName")String tagName);

    void subByTid(@Param("tid") Long tid,@Param("tagUses") Integer tagUses);
}




