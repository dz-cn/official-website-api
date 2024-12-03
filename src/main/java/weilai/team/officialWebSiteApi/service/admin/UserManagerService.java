package weilai.team.officialWebSiteApi.service.admin;

import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateTeamUserInfoDTO;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import java.util.List;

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

    /**
     * 获取团队用户列表
     * @return 响应结果
     */
    ResponseResult<?> getTeamUserList(Integer pageNumber, Integer pageSize);

    /**
     * 修改团队用户的信息
     * @param updateTeamUserInfoDTO 修改的信息
     * @return 响应结果
     */
    ResponseResult<?> modifyTeamUserInfo(UpdateTeamUserInfoDTO updateTeamUserInfoDTO);

    /**
     * 删除团队用户的信息
     * @param id 用户id
     * @return 响应结果
     */
    ResponseResult<?> deleteTeamUserInfo(List<Long> id);

    /**
     * 获取用户列表
     * @param grade 年级
     * @param group 组
     * @param pageNumber 页码
     * @param pageSize 页面大小
     * @return 响应结果
     */
    ResponseResult<?> getUserListByGroup(String grade, String group, Integer pageNumber, Integer pageSize);
}
