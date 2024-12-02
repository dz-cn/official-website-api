package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateTeamUserInfoDTO;
import weilai.team.officialWebSiteApi.service.admin.UserManagerService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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


    /*
    权限管理
     */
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

    /*
    通讯录
     */
    @GetMapping("/teamInfo/getTeamUserList/{pageNumber}/{pageSize}")
    @ApiOperation("获取团队用户的列表")
    public ResponseResult<?> getTeamUserList(@PathVariable Integer pageNumber,@PathVariable Integer pageSize){
        return userManagerService.getTeamUserList(pageNumber,pageSize);
    }

    @PutMapping("/teamInfo/modifyTeamUserInfo")
    @ApiOperation("修改团队用户的信息")
    public ResponseResult<?> modifyTeamUserInfo(@RequestBody UpdateTeamUserInfoDTO updateTeamUserInfoDTO){
        return userManagerService.modifyTeamUserInfo(updateTeamUserInfoDTO);
    }

    @DeleteMapping("/teamInfo/deleteTeamUserInfo")
    @ApiOperation("删除团队用户的信息")
    public ResponseResult<?> deleteTeamUserInfo(Long[] id){
        return userManagerService.deleteTeamUserInfo(Arrays.asList(id));
    }
}
