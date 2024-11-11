package weilai.team.officialWebSiteApi.service.admin;

import weilai.team.officialWebSiteApi.entity.admin.DTO.AccountPasswordDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.TokenVO;
import weilai.team.officialWebSiteApi.util.ResponseResult;

/**
* @author 王科林
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2024-11-09 22:11:08
*/
public interface LoginService {

    /**
     * 用户名密码登录
     * @param accountPasswordDTO 用户名密码
     * @return 登录结果
     */
    ResponseResult<TokenVO> login(AccountPasswordDTO accountPasswordDTO);
}
