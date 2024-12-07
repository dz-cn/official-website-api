package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.*;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * @author lzw
 * @date 2024/11/11 15:03
 * @description 作用：招新面试的controller
 */
@RestController
@RequestMapping("recruit/interview")
@Api(tags = "招新面试",description = "")
public class RecruitInterviewController {

    @Resource
    private RecruitInterviewService recruitInterviewService;


    @GetMapping("/listAllInterview")
    @ApiOperation("获取所有面试的人员")
    public ResponseResult<?> listAllInterview(@Valid RecruitInterviewDTO interviewDTO, HttpServletRequest request) {
        return recruitInterviewService.listAllInterview(interviewDTO,request);
    }


    @PostMapping("/scheduleInterviewer")
    @ApiOperation("安排面试官")
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO){
        return recruitInterviewService.scheduleInterviewer(scheduleInterviewDTO);
    }

    @PostMapping("/comment")
    @ApiOperation("面试官评价")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id",value = "面试记录的id",dataType = "Long",required = true),
            @ApiImplicitParam(name = "comment",value = "面试官的评价",dataType = "String",required = true),
            @ApiImplicitParam(name = "status",value = "1待反馈；2已录取；3未录取）",dataType = "Integer",required = true),
            @ApiImplicitParam(name = "round", value = "1是一面，2是二面",dataType = "Integer")
    })
    public ResponseResult<?> insertComment(Long id,String comment,Integer status,Integer round){
        return recruitInterviewService.insertComment(id,comment,status,round);
    }


    @GetMapping("/listAllHr")
    @ApiOperation("获取所有面试官")
    @ApiImplicitParam(name = "name",value = "面试官的名字(查询)",dataType = "String")
    public ResponseResult<?> listAllHr(@Valid PageDTO pageDTO, String name){
        return recruitInterviewService.listAllHr(pageDTO,name);
    }


    @GetMapping("/getComment/{id}")
    @ApiOperation("根据面试记录的id获取面评")
    @ApiImplicitParam(name = "id",value = "根据id查询",dataType = "Integer")
    public ResponseResult<?> getComment(@PathVariable Integer id){
        return recruitInterviewService.getComment(id);
    }




}
