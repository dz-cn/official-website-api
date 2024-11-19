package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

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

    @ApiOperation("获取用户基本信息")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "userId",value = "用户id",paramType = "path",required = true)
    })
    @GetMapping("/getUserInfoByUserId/{userId}")
    public ResponseResult<?> getUserInfoByUserId(@PathVariable Long userId){
        return userService.getUserInfoByUserId(userId);
    }

    @ApiOperation("更新用户信息")
    @PutMapping("/updateUserInfo")
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request){
        return userService.updateUserInfo(updateUserInfoDTO,request);
    }

    @ApiOperation("获取指定用户的课表")
    @GetMapping("/getUserCourse/{userId}")
    public ResponseResult<?> getUserCourse(@PathVariable Long userId){
        return userService.getUserCourse(userId);
    }
}
