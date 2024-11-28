package weilai.team.officialWebSiteApi.service.recruit.impl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitInterview;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitInterviewMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
/**
 * @author lzw
 * @date 2024/11/11 15:08
 * @description 作用：招新的面试相关业务实现
 */
@Service
public class RecruitInterviewServiceImpl implements RecruitInterviewService {
    @Resource
    private RecruitInterviewMapper recruitInterviewMapper;
    @Override
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO) {
        RecruitInterview recruitInterview = new RecruitInterview();
        BeanUtils.copyProperties(scheduleInterviewDTO,recruitInterview);
        LogUtil.info("插入的对象为：" + recruitInterview);
        recruitInterviewMapper.insert(recruitInterview);
        return ResponseResult.OK;
    }
}
