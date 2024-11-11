package weilai.team.officialWebSiteApi.mapper.admin;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 王科林
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2024-11-09 22:11:08
* @Entity weilai.team.officialWebSiteApi.entity.admin.DO.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据用户名(账号)查询用户信息
     * @param username 用户名(账号)
     * @return 单个用户
     */
    User selectAllByUsername(@Param("username") String username);
}




