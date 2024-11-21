package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.entity.postComment.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitManageService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
/**
 * @author lzw
 * @date 2024/11/11 15:04
 * @description 作用：招新管理的侯选人查询
 */
@RestController
@RequestMapping("/recruit/manage")
@Api(tags = "招新管理",description = "")
public class RecruitManageController {

    /*
        招新管理的service，对应管理候选人
     */
    @Resource
    private RecruitManageService recruitManageService;


    @Resource
    private FileService fileService;


    @GetMapping("/listAllRecruitUser")
    @ApiOperation("获取所有提交报名的人员（或按条件查询）")
    public ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO){
        return recruitManageService.listAllRecruitUser(recruitQueryDTO);
    }

}
