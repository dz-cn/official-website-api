package weilai.team.officialWebSiteApi.mapper.post;

import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 35543
* @description 针对表【user_collect(用户的收藏[贴子])】的数据库操作Mapper
* @createDate 2024-11-13 16:30:33
* @Entity weilai.team.officialWebSiteApi.entity.post.DO.UserCollect
*/
@Mapper
public interface UserCollectMapper extends BaseMapper<UserCollect> {

}




