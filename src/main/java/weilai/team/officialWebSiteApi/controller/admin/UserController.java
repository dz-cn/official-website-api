package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.*;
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

    @GetMapping("/getUserInfoByUserId/{userId}")
    @ApiOperation("获取用户基本信息")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "userId",value = "用户id",paramType = "path",required = true)
    })
    public ResponseResult<?> getUserInfoByUserId(@PathVariable Long userId){
        return userService.getUserInfoByUserId(userId);
    }

    @PutMapping("/updateUserInfo")
    @ApiOperation("更新用户信息")
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request){
        return userService.updateUserInfo(updateUserInfoDTO,request);
    }

    @GetMapping("/getUserCourse/{userId}")
    @ApiOperation("获取指定用户的课表")
    public ResponseResult<?> getUserCourse(@PathVariable Long userId){
        return userService.getUserCourse(userId);
    }

    @GetMapping("/getUserPost")
    @ApiOperation("获取指定用户的贴子")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId",value = "用户id",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "显示页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> getUserPost(Long userId, Integer pageNumber,Integer pageSize){
        return userService.getUserPost(userId,pageNumber,pageSize);
    }

    @GetMapping("/getUserCollect")
    @ApiOperation("获取指定用户的收藏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId",value = "用户id",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "显示页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> getUserCollect(Long userId, Integer pageNumber,Integer pageSize){
        return userService.getUserCollect(userId,pageNumber,pageSize);
    }
}
