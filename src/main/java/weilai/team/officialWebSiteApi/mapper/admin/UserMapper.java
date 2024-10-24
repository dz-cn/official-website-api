package weilai.team.officialWebSiteApi.mapper.admin;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    User selectAllByUsername(@Param("username") String username);
}




