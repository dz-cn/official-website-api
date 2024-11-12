package weilai.team.officialWebSiteApi.service.admin;

import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletRequest;

/**
 * ClassName:UserService
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 11:45
 */
public interface UserService {

    /**
     * 获取登录用户的信息
     * @param request 当前登录用户
     * @return 登录用户信息
     */
    ResponseResult<?> getUserInfo(HttpServletRequest request);
}
