package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * ClassName:UserController
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 11:44
 */
@RestController
@Api(tags = "用户信息相关操作",description = " ")
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @ApiOperation("获取登录用户的信息")
    @GetMapping("/getUserInfo")
    public ResponseResult<?> getUserInfo(HttpServletRequest request){
        return userService.getUserInfo(request);
    }

    @ApiOperation("获取其他用户信息")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "userId",value = "用户id",dataType = "ref",paramType = "path",required = true)
    })
    @GetMapping("/getUserInfoByUserId/{userId}")
    public ResponseResult<?> getUserInfoByUserId(@PathVariable Long userId){
        return userService.getUserInfoByUserId(userId);
    }

    @ApiOperation("更新用户信息")
    @PutMapping("/updateUserInfo")
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO,HttpServletRequest request){
        return userService.updateUserInfo(updateUserInfoDTO,request);
    }
}
