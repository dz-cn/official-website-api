package weilai.team.officialWebSiteApi.controller.admin;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.entity.admin.DTO.AccountPasswordDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.TokenVO;
import weilai.team.officialWebSiteApi.service.admin.LoginService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;

@RestController
@RequestMapping("/index")
public class LoginController {

    @Resource
    private LoginService loginService;

    @PostMapping("/login")
    public ResponseResult<TokenVO> login(AccountPasswordDTO accountPasswordDTO){
        return loginService.login(accountPasswordDTO);
    }
}
