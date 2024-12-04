package weilai.team.officialWebSiteApi.controller.admin;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import io.swagger.annotations.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UserCourseDTO;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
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

    @GetMapping("/getUserInfoByUserId/{userId}")
    @ApiOperation("获取指定用户基本信息")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "userId",value = "用户id",paramType = "path",required = true)
    })
    public ResponseResult<?> getUserInfoByUserId(@NotNull @PathVariable Long userId){
        return userService.getUserInfoByUserId(userId);
    }

    @PutMapping("/updateUserInfo")
    @ApiOperation("更新当前用户信息")
    public ResponseResult<?> updateUserInfo(@RequestBody UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request){
        return userService.updateUserInfo(updateUserInfoDTO,request);
    }

    @PutMapping("/updateUserHeadPortrait")
    @ApiOperation("更新当前用户头像")
    @ApiImplicitParam(name = "headPortrait",value = "头像文件",required = true)
    public ResponseResult<?> updateUserHeadPortrait(@NotNull MultipartFile headPortrait, HttpServletRequest request){
        return userService.updateUserHeadPortrait(headPortrait,request);
    }

    @PutMapping("/updateUserLifePhoto")
    @ApiOperation("更新当前用户生活照片")
    @ApiImplicitParam(name = "lifePhoto",value = "生活照片文件",required = true)
    public ResponseResult<?> updateUserLifePhoto(@NotEmpty List<MultipartFile> lifePhoto, HttpServletRequest request){
        return userService.updateUserLifePhoto(lifePhoto,request);
    }

    @GetMapping("/getUserCourse/{userId}")
    @ApiOperation("获取指定用户的课表")
    public ResponseResult<?> getUserCourse(@NotNull @PathVariable Long userId){
        return userService.getUserCourse(userId);
    }

    @PostMapping("/addUserCourse")
    @ApiOperation("添加当前用户的课表")
    public ResponseResult<?> addUserCourse(@Valid @RequestBody UserCourseDTO userCourseDTO, HttpServletRequest request) throws MysqlDataTruncation {
        return userService.setUserCourse(userCourseDTO,request);
    }

    @DeleteMapping("/deleteUserCourse/{oneCourseId}")
    @ApiOperation("删除当前用户的某个课程")
    @ApiImplicitParam(name = "oneCourseId",value = "课程id",required = true)
    public ResponseResult<?> deleteUserCourse(@NotNull @PathVariable Long oneCourseId,HttpServletRequest request) {
        return userService.deleteUserCourse(oneCourseId,request);
    }

    @PutMapping("/updateUserCourse")
    @ApiOperation("更新当前用户的某个课程")
    @ApiImplicitParam(name = "oneCourseId",value = "课程id",required = true)
    public ResponseResult<?> updateUserCourse(@Valid @RequestBody UserCourseDTO userCourseDTO,HttpServletRequest request) throws MysqlDataTruncation {
        return userService.updateUserCourse(userCourseDTO,request);
    }

    @GetMapping("/getUserPost")
    @ApiOperation("获取指定用户的贴子")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId",value = "用户id",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "显示页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> getUserPost(@NotNull Long userId, @NotNull Integer pageNumber,@NotNull Integer pageSize){
        return userService.getUserPost(userId,pageNumber,pageSize);
    }

    @GetMapping("/getUserCollect")
    @ApiOperation("获取指定用户的收藏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId",value = "用户id",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "显示页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> getUserCollect(@NotNull Long userId,@NotNull Integer pageNumber,@NotNull Integer pageSize){
        return userService.getUserCollect(userId,pageNumber,pageSize);
    }

    @GetMapping("/searchUser")
    @ApiOperation("模糊查询用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "content",value = "搜索框内容"),
            @ApiImplicitParam(name = "pageNumber",value = "显示页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> searchUser(String content,@NotNull Integer pageNumber,@NotNull Integer pageSize){
        return userService.searchUser(content,pageNumber,pageSize);
    }
}
