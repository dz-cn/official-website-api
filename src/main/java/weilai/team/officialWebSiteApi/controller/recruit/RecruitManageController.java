package weilai.team.officialWebSiteApi.controller.recruit;

import io.swagger.annotations.*;
import org.simpleframework.xml.core.Validate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitManageService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @author lzw
 * @date 2024/11/11 15:04
 * @description 作用：招新管理的侯选人查询
 */
@RestController
@RequestMapping("/recruit/manage")
@Api(tags = "招新管理", description = "")
public class RecruitManageController {

    /*
        招新管理的service，对应管理候选人
     */
    @Resource
    private RecruitManageService recruitManageService;


    @GetMapping("/listAllRecruitUser")
    @ApiOperation("获取所有提交报名的人员（或按条件查询）")
    public ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO) {
        return recruitManageService.listAllRecruitUser(recruitQueryDTO);
    }

    @PutMapping("/updateRecruitUserStatus")
    @ApiOperation("修改招新报名人员的状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "招新报名人员id,可以多个", dataType = "Integer", required = true, allowMultiple = true),
            @ApiImplicitParam(name = "interviewStatus", value = "招新报名人员状态,1报名失败3面试通过4待二面5淘汰", dataType = "Integer", required = true)
    })
    public ResponseResult<?> updateRecruitUserStatus(@RequestParam Integer[] ids, @RequestParam Integer interviewStatus) {
        return recruitManageService.updateRecruitUserStatus(ids, interviewStatus);
    }


    @GetMapping("/resultExport")
    @ApiOperation("导出录取的结果（暂未设置条件）")
    public ResponseResult<?> resultExport(HttpServletResponse response) {
        return recruitManageService.resultExport(response);
    }

}
