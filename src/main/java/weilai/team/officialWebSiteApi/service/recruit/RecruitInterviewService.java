package weilai.team.officialWebSiteApi.service.recruit;

import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.util.ResponseResult;

/**
 * @author lzw
 * @date 2024/11/11 15:07
 * @description 作用：招新的面试相关业务
 */
public interface RecruitInterviewService{

    /**
     * 安排面试官
     * @param scheduleInterviewDTO 参数
     * @return 返回结果
     */
    ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO);
}
