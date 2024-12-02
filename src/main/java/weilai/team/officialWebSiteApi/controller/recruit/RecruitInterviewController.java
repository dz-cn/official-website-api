package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.*;
import org.springframework.web.bind.annotation.*;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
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
    @ApiImplicitParam(name = "interviewStatus",value = "面试的等级（2代表一面，4代表二面，6代表待反馈）",dataType = "Integer",required = true)
    public ResponseResult<?> listAllInterview(PageDTO pageDTO, Integer interviewStatus) {
        return recruitInterviewService.listAllInterview(pageDTO, interviewStatus);
    }


    @PostMapping("/scheduleInterviewer")
    @ApiOperation("安排面试官")
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO){
        return recruitInterviewService.scheduleInterviewer(scheduleInterviewDTO);
    }

    @PostMapping("/comment")
    @ApiOperation("面试官评价")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId",value = "用户的id",dataType = "Long",required = true),
            @ApiImplicitParam(name = "interviewComment",value = "面试官的评价",dataType = "String",required = true),
            @ApiImplicitParam(name = "interviewStatus",value = "面试的等级（2代表一面评价，4代表二面的评价）",dataType = "Integer",required = true)
    })
    public ResponseResult<?> insertComment(Long userId,String interviewComment,Integer interviewStatus){
        return recruitInterviewService.insertComment(userId,interviewComment,interviewStatus);
    }


    @GetMapping("/listAllHr")
    @ApiOperation("获取所有面试官")
    @ApiImplicitParam(name = "name",value = "面试官的名字(查询)",dataType = "String")
    public ResponseResult<?> listAllHr(PageDTO pageDTO,String name){
        return recruitInterviewService.listAllHr(pageDTO,name);
    }
}
