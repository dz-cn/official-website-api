package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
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
@ResponseBody
@RequestMapping("/recruit/manage/")
@Api("招新管理的候选人")
public class RecruitManageController {

    /*
        招新管理的service，对应管理候选人
     */
    @Resource
    private RecruitManageService recruitManageService;


    @Resource
    private FileService fileService;


    @GetMapping("/listAllRecruitUser")
    @ApiOperation("获取所有提交报名的人员")
    public ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO){
        return recruitManageService.listAllRecruitUser(recruitQueryDTO);
    }


    @PostMapping("uploadFile")
    @ApiOperation("上传文件")
    public String uploae(MultipartFile file){
        return fileService.uploadFile(file, FileDirEnum.RECRUIT);
    }
}
