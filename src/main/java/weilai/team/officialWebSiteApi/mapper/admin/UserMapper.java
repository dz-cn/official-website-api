package weilai.team.officialWebSiteApi.mapper.admin;
import java.util.Date;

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
     * @param account 用户名(账号)
     * @return 单个用户
     */
    User selectAllByUsernameOrEmail(@Param("account") String account);

    /**
     * 根据邮箱修改密码
     * @param password 密码
     * @param email 邮箱
     * @return 影响行数
     */
    int updatePasswordByEmail(@Param("password") String password, @Param("email") String email);

    /**
     * 根据用户的账号或邮箱修改最后登录时间
     * @param lastLoginTime 最后的登录时间
     * @param account 账号或邮箱
     * @return 影响行数
     */
    int updateLastLoginTimeByUsernameOrEmail(@Param("lastLoginTime") Date lastLoginTime, @Param("account") String account);
}




