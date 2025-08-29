package weilai.team.officialWebSiteApi.controller.admin;

import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.service.admin.AttendanceManagementService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.Values;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static weilai.team.officialWebSiteApi.service.admin.impl.AttendanceManagementServiceImpl.DETAIL;
import static weilai.team.officialWebSiteApi.util.Values.*;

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
@CrossOrigin //允许所有请求进来
public class AttendanceManagement {
    @Resource
    private AttendanceManagementService AMService;

    @ApiOperation("获取考勤信息 -- 一段时间")
    @GetMapping("/getCheckInfoByTimeSpan")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "from",value = "开始时间(最大间隔7天)",required = true),
            @ApiImplicitParam(name = "to",value = "结束时间",required = true),
            @ApiImplicitParam(name = "pageNumber",value = "页码",required = true),
            @ApiImplicitParam(name = "pageSize",value = "每页条数",required = true)
    })
    public ResponseResult<?> getCheckInfoByTimeSpan(Date from,Date to, String group, Long pageNumber, Long pageSize){
        return AMService.getAttendanceInfoByTimeSpan(from,to,Arrays.asList(group),pageNumber,pageSize);
    }

    @ApiOperation("获取考勤信息 -- 单个时间")
    @GetMapping("/getAttendanceInfoBySingleTime")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "time",value = "时间",required = true),
            @ApiImplicitParam(name = "group",value = "组别（传入”全部“，即查询全部）",required = true)
    })
    public ResponseResult<?> getAttendanceInfoBySingleTime(String time,String group){
        return AMService.getAttendanceInfoBySingleTime(new Date(),group);
    }

    @ApiOperation("获取考勤信息 -- 应到人名单")
    @GetMapping("/getAttendanceInfoShould")
    public ResponseResult<?> getAttendanceInfoShould(){
        return ResponseResult.OK.put(DETAIL.get(USER_SHOULD_NAMES));
    }

    @ApiOperation("获取考勤信息 -- 实到人名单")
    @GetMapping("/getAttendanceInfoCurrent")
    public ResponseResult<?> getAttendanceInfoCurrent(){
        return ResponseResult.OK.put(DETAIL.get(USER_CURRENT_NAMES));
    }

    @ApiOperation("获取考勤信息 -- 请假人名单")
    @GetMapping("/getAttendanceInfoLeaves")
    public ResponseResult<?> getAttendanceInfoLeaves(){
        return ResponseResult.OK.put(DETAIL.get(USER_LEAVES_NAMES));
    }

    @ApiOperation("获取考勤信息 -- 迟到人名单")
    @GetMapping("/getAttendanceInfoLate")
    public ResponseResult<?> getAttendanceInfoLate(){
        return ResponseResult.OK.put(DETAIL.get(USER_LATE_NAMES));
    }
}
