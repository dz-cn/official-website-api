package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.recruit.dto.RecruitFormDTO;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
/**
 * @author lzw
 * @date 2024/11/11 15:02
 * @description 作用：招新报名的控制器
 */
@RestController
@ResponseBody
@RequestMapping("/api/recruit")
@Api(tags = "招新报名")
public class RecruitRegisterController {

    /*
     * 注入招新报名的service
     */
   @Autowired
   private RecruitRegisterService recruitRegisterService;


    @PostMapping("/register")
    @ApiOperation(value = "招新报名")
    public ResponseResult<Void> recruitRegister(@ApiParam("报名的表单") RecruitFormDTO recruitFormDTO) {
//        return recruitRegisterService.recruitRegister(recruitFormDTO);
    }
}
