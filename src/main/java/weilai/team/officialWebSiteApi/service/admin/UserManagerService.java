package weilai.team.officialWebSiteApi.service.admin;

import weilai.team.officialWebSiteApi.util.ResponseResult;

/**
 * ClassName:UserManagerService
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/2 9:50
 */
public interface UserManagerService {

    /**
     * 获取用户列表
     * @return 用户列表
     */
    ResponseResult<?> getUserList(Integer pageNumber, Integer pageSize);

    /**
     * 设置用户权限
     * @param userId 用户id
     * @param authority 权限
     * @return 响应结果
     */
    ResponseResult<?> setUserAuthorities(Long userId, Integer authority);

    /**
     * 删除用户权限
     * @param userId 用户id
     * @param authority 权限
     * @return 响应结果
     */
    ResponseResult<?> deleteUserAuthorities(Long userId, Integer authority);
}
