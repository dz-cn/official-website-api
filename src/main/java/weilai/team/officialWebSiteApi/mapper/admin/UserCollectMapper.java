package weilai.team.officialWebSiteApi.mapper.admin;

import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCollect;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 王科林
* @description 针对表【user_collect(用户的收藏[贴子])】的数据库操作Mapper
* @createDate 2024-11-11 10:14:01
* @Entity weilai.team.officialWebSiteApi.entity.admin.DO.UserCollect
*/
@Mapper
public interface UserCollectMapper extends BaseMapper<UserCollect> {

}




