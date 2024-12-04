package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DTO.AddUserDTO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.ModifyUserAuthDTO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.SetUserGroupLadle;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateTeamUserInfoDTO;
import weilai.team.officialWebSiteApi.service.admin.UserManagerService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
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
    @GetMapping("/permission/getUserList")
    @ApiOperation("获取用户的列表")
    public ResponseResult<?> getUserList(@NotNull Integer pageNumber,@NotNull Integer pageSize) {
        return userManagerService.getUserList(pageNumber, pageSize);
    }

    @PutMapping("/permission/resetUserAuthorities")
    @ApiOperation("修改用户的权限")
    public synchronized ResponseResult<?> modifyUserAuthorities(@Valid @RequestBody ModifyUserAuthDTO modifyUserAuthDTO) {
        return userManagerService.modifyUserAuthorities(modifyUserAuthDTO);
    }

    @GetMapping("/permission/searchUser")
    @ApiOperation("模糊查询用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "content", value = "搜索内容"),
            @ApiImplicitParam(name = "authorities", value = "权限"),
            @ApiImplicitParam(name = "pageNumber", value = "页码", required = true),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", required = true)
    })
    public ResponseResult<?> reachUser(String content, String[] authorities,@NotNull Integer pageNumber,@NotNull Integer pageSize) {
        return userManagerService.reachUser(content, authorities, pageNumber, pageSize);
    }

    /*
    通讯录
     */
    @GetMapping("/teamInfo/getTeamUserList/{pageNumber}/{pageSize}")
    @ApiOperation("获取团队用户的列表")
    public ResponseResult<?> getTeamUserList(@NotNull @PathVariable Integer pageNumber,@NotNull @PathVariable Integer pageSize) {
        return userManagerService.getTeamUserList(pageNumber, pageSize);
    }

    @GetMapping("/teamInfo/getUserListByGroup")
    @ApiOperation("根据年级和组别获取用户列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "grade", value = "年级", required = true),
            @ApiImplicitParam(name = "group", value = "组别", required = true),
            @ApiImplicitParam(name = "pageNumber", value = "页码", required = true),
            @ApiImplicitParam(name = "pageSize", value = "页面大小", required = true)
    })
    public ResponseResult<?> getUserListByGroup(@NotBlank String grade,@NotBlank String group,@NotNull Integer pageNumber,@NotNull Integer pageSize) {
        return userManagerService.getUserListByGroup(grade, group, pageNumber, pageSize);
    }

    @PutMapping("/teamInfo/modifyTeamUserInfo")
    @ApiOperation("修改团队用户的信息")
    public synchronized ResponseResult<?> modifyTeamUserInfo(@RequestBody UpdateTeamUserInfoDTO updateTeamUserInfoDTO) {
        return userManagerService.modifyTeamUserInfo(updateTeamUserInfoDTO);
    }

    @DeleteMapping("/teamInfo/deleteTeamUserInfo")
    @ApiOperation("删除团队用户的信息")
    public synchronized ResponseResult<?> deleteTeamUserInfo(@NotEmpty Long[] id) {
        return userManagerService.deleteTeamUserInfo(Arrays.asList(id));
    }

    @GetMapping("/teamInfo/searchTeamUser")
    @ApiOperation("模糊查询团队用户")
    @ApiImplicitParam(name = "content", value = "搜索内容", required = true)
    public ResponseResult<?> searchTeamUser(@NotBlank String content) {
        return userManagerService.searchTeamUser(content);
    }

    @GetMapping("/teamInfo/getTeamUser")
    @ApiOperation("获取团队用户")
    @ApiImplicitParam(name = "userId", value = "用户id", required = true)
    public ResponseResult<?> getTeamUser(@NotNull Long userId) {
        return userManagerService.getTeamUser(userId);
    }

    @PostMapping("/teamInfo/setGroupLabel")
    @ApiOperation("设置组长")
    public ResponseResult<?> setGroupLabel(@Valid @RequestBody SetUserGroupLadle setUserGroupLadle) {
        return userManagerService.setGroupLabel(setUserGroupLadle);
    }

    @PostMapping("/teamInfo/addUsers")
    @ApiOperation("批量导入用户")
    public ResponseResult<?> addUsers(@NotNull MultipartFile file){
        return userManagerService.addUsers(file);
    }

    @PostMapping("/teamInfo/assUser")
    @ApiOperation("添加用户")
    public ResponseResult<?> addUser(@Valid @RequestBody AddUserDTO addUserDTO){
        return userManagerService.addUser(addUserDTO);
    }
}
