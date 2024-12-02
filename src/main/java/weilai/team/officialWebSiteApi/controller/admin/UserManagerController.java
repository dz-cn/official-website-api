package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.service.admin.UserManagerService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;

/**
 * ClassName:UserManagerController
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/2 9:50
 */
@RestController
@RequestMapping("/userManager")
@Api(tags = "用户管理相关操作",description = " ")
public class UserManagerController {

    @Resource
    private UserManagerService userManagerService;

    @GetMapping("/getUserList")
    @ApiOperation("获取用户的列表")
    public ResponseResult<?> getUserList(Integer pageNumber,Integer pageSize){
        return userManagerService.getUserList(pageNumber,pageSize);
    }

    @PutMapping("/resetUserAuthorities/{userId}/{authority}")
    @ApiOperation("添加用户的权限")
    public ResponseResult<?> setUserAuthorities(@PathVariable Long userId, @PathVariable Integer authority){
        return userManagerService.setUserAuthorities(userId,authority);
    }

    @PutMapping("/deleteUserAuthorities/{userId}/{authority}")
    @ApiOperation("删除用户的权限")
    public ResponseResult<?> deleteUserAuthorities(@PathVariable Long userId, @PathVariable Integer authority){
        return userManagerService.deleteUserAuthorities(userId,authority);
    }

}
