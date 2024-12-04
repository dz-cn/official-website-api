package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.admin.DTO.AccountPasswordDTO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.FindPasswordDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.TokenVO;
import weilai.team.officialWebSiteApi.service.admin.LoginService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@RestController
@Api(tags = "登录页面相关操作",description = " ")
@RequestMapping("/index")
public class LoginController {

    @Resource
    private LoginService loginService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public synchronized ResponseResult<?> login(@Valid @RequestBody AccountPasswordDTO accountPasswordDTO){
        return loginService.login(accountPasswordDTO);
    }

    @ApiOperation("获取验证码")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "email",value = "邮箱",dataType = "String",paramType = "path")
    })
    @GetMapping("/sendEmailCode/{email}")
    public synchronized ResponseResult<?> sendEmailCode(@NotBlank(message = "邮箱不能为空") @PathVariable String email){
        return loginService.sendEmailCode(email);
    }

    @ApiOperation("找回密码")
    @PutMapping("/findPassword")
    public synchronized ResponseResult<?> findPassword(@Valid @RequestBody FindPasswordDTO findPasswordDTO){
        return loginService.findPassword(findPasswordDTO);
    }

    @ApiOperation("注销登录")
    @DeleteMapping("/logout")
    public ResponseResult<?> logout(HttpServletRequest request){
        return loginService.logout(request);
    }
}
