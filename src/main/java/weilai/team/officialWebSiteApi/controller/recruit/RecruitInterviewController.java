package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

    @PostMapping("/scheduleInterviewer")
    @ApiOperation("安排面试官")
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO){
        return recruitInterviewService.scheduleInterviewer(scheduleInterviewDTO);
    }


}
