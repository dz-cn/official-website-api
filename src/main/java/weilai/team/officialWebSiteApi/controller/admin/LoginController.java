package weilai.team.officialWebSiteApi.controller.admin;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UsernamePasswordDTO;
import weilai.team.officialWebSiteApi.service.admin.LoginService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;

@RestController
@RequestMapping("/index")
public class LoginController {

    @Resource
    private LoginService loginService;

    public ResponseResult<?> loginByUsername(UsernamePasswordDTO usernamePasswordDTO){
        return loginService.loginByUsername(usernamePasswordDTO);
    }
}
