package weilai.team.officialWebSiteApi.mapper.admin;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserGroupLeader;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 王科林
* @description 针对表【user_group_leader】的数据库操作Mapper
* @createDate 2024-12-03 21:26:25
* @Entity weilai.team.officialWebSiteApi.entity.admin.DO.UserGroupLeader
*/
@Mapper
public interface UserGroupLeaderMapper extends BaseMapper<UserGroupLeader> {

    /**
     * 根据组别查询组长id
     * @param groupPostiton 组别
     * @return 组长id
     */
    Long selectGroupLeaderIdByGroupPostiton(@Param("groupPostiton") String groupPostiton);
}




