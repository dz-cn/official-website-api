package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitFormDTO;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

/**
 * @author lzw
 * @date 2024/11/11 15:02
 * @description 作用：招新报名的控制器
 */
@RestController
@ResponseBody
@RequestMapping("/recruit/user")
@Api(tags = "招新报名")
public class RecruitRegisterController {
    /*
     * 注入招新报名的service
     */
   @Autowired
   private RecruitRegisterService recruitRegisterService;

    @PostMapping("/register")
    @ApiOperation(value = "招新报名")
    public ResponseResult<?> recruitRegister(@Validated RecruitFormDTO recruitFormDTO) {
        return recruitRegisterService.recruitRegister(recruitFormDTO);
    }


    @GetMapping("/sendEmailCode/{email}")
    @ApiOperation("报名发送验证码")
    @ApiImplicitParam(name = "email", value = "邮箱地址", required = true, dataType = "String")
    public ResponseResult<?> sendCaptcha(@PathVariable String email) {
        return recruitRegisterService.sendCaptcha(email);
    }

    @GetMapping("/listAllClass")
    @ApiOperation("获取所有支持报名的班级")
    public ResponseResult<?> listAllClass(){
        return recruitRegisterService.listAllClass();
    }





}
