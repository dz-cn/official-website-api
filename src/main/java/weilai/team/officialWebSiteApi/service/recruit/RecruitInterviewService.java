package weilai.team.officialWebSiteApi.service.recruit;

import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitInterviewDTO;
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

    /**
     * 面试官评价
     * @param userId 用户的id
     * @param interviewComment 面试官的评价
     * @param interviewStatus 一面或二面
     * @return 返回结果
     */
    ResponseResult<?> insertComment(Long userId, String interviewComment, Integer interviewStatus);

    /**
     * 获取所有的面试人员
     * @param interviewDTO 查询的参数
     * @return 返回结果
     */
    ResponseResult<?> listAllInterview(RecruitInterviewDTO interviewDTO);

    /**
     * 获取所有的面试官
     * @param pageDTO 分页参数
     * @param name 姓名
     * @return 返回结果
     */
    ResponseResult<?> listAllHr(PageDTO pageDTO,String name);
}
