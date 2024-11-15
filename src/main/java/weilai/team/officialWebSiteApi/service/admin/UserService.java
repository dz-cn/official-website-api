package weilai.team.officialWebSiteApi.service.admin;

import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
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

    /**
     * 账号获取用户信息
     * @param userId 用户账号[学号]
     * @return 用户信息
     */
    ResponseResult<?> getUserInfoByUserId(Long userId);

    /**
     * 跟新当前用户的信息
     *
     * @param updateUserInfoDTO 更新后的数据
     * @param request 当前登录用户
     * @return 更新结果
     */
    ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request);
}
