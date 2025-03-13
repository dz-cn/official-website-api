package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.service.admin.AttendanceManagementService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * ClassName:AttendanceManagement
 * Description:
 *
 * @Author:独酌
 * @Create:2025/3/11 10:54
 */
@RestController
@Api(tags = "考勤信息",description = " ")
@RequestMapping("/Attendance")
public class AttendanceManagement {
    @Resource
    private AttendanceManagementService AMService;

    @GetMapping("/getCheckInfoByTimeSpan")
    @ApiParam("获取考勤信息 -- 一段时间")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "from",value = "开始时间(最大间隔7天)",required = true),
            @ApiImplicitParam(name = "to",value = "结束时间",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true),
            @ApiImplicitParam(name = "group",value = "组别（传入”全部“，即查询全部）",required = true)
    })
    public ResponseResult<?> getCheckInfoByTimeSpan(Date from,Date to, List<String> group, Long pageNumber, Long pageSize){
        return AMService.getAttendanceInfoByTimeSpan(from,to,group,pageNumber,pageSize);
    }

    @ApiParam("获取考勤信息 -- 单个时间")
    @GetMapping("/getAttendanceInfoBySingleTime")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "time",value = "时间",required = true),
            @ApiImplicitParam(name = "group",value = "组别（传入”全部“，即查询全部）",required = true)
    })
    public ResponseResult<?> getAttendanceInfoBySingleTime(Date time,String group){
        return AMService.getAttendanceInfoBySingleTime(time,group);
    }
}
