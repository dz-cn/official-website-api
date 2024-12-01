package weilai.team.officialWebSiteApi.service.recruit.impl;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitInterview;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.HrVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.PageVO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.InterviewStatueEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitInterviewMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lzw
 * @date 2024/11/11 15:08
 * @description 作用：招新的面试相关业务实现
 */
@Service
public class RecruitInterviewServiceImpl implements RecruitInterviewService {
    @Resource
    private RecruitInterviewMapper recruitInterviewMapper;

    @Resource
    private UserMapper userMapper;
    @Autowired
    private RecruitMapper recruitMapper;


    @Override
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO) {
        RecruitInterview recruitInterview = new RecruitInterview();
        BeanUtils.copyProperties(scheduleInterviewDTO, recruitInterview);
        LogUtil.info("插入的对象为：" + recruitInterview);
        recruitInterviewMapper.insert(recruitInterview);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> insertComment(Long userId, String interviewComment, Integer interviewStatus) {
        if (userId == null || interviewStatus == null || StringUtils.isBlank(interviewComment)) {
            return ResponseResult.PARAM_IS_NULL_OR_EMPTY;
        }

        LambdaUpdateWrapper<RecruitInterview> updateWrapper = new UpdateWrapper<RecruitInterview>()
                .lambda()
                .eq(RecruitInterview::getUserId, userId);
        if (interviewStatus.equals(InterviewStatueEnum.WAIT_INTERVIEW.getCode())) {
            //代表一面
            updateWrapper.set(RecruitInterview::getFirstComment, interviewComment);
        } else if (interviewStatus.equals(InterviewStatueEnum.WAIT_SECOND_INTERVIEW.getCode())) {
            //代表二面
            updateWrapper.set(RecruitInterview::getFirstComment, interviewComment);
        } else {
            return ResponseResult.INTERVIEW_STATUS_NOT_EXIST;
        }
        recruitInterviewMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> listAllInterview(PageDTO pageDTO, Integer interviewStatus) {
        if (interviewStatus == null) {
            return ResponseResult.PARAM_IS_NULL_OR_EMPTY;
        }
        //搜索面试状态是246的用户
        Page<RecruitInterview> recruitInterviewPage = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        LambdaQueryWrapper<RecruitInterview> queryWrapper = new QueryWrapper<RecruitInterview>()
                .lambda()
                .eq(RecruitInterview::getInterviewStatus, interviewStatus);
        Page<RecruitInterview> recruitInterviewList = recruitInterviewMapper.selectPage(recruitInterviewPage, queryWrapper);
        return ResponseResult.OK.put(recruitInterviewList);
    }

    @Override
    public ResponseResult<?> listAllHr(PageDTO pageDTO, String name) {
        Page<User> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        //查询面试官的id、姓名、头像
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                .lambda()
                .eq(User::getIsInterview, 1)
                .like(name != null, User::getName, name)
                .select(User::getId, User::getName, User::getHeadPortrait);

        Page<User> userPage = userMapper.selectPage(page, queryWrapper);
        List<User> userList = userPage.getRecords();
        //将userList集合转换为HrVO集合
        List<HrVO> hrVOList = userList.stream().map(user -> {
            HrVO vo = new HrVO();
            BeanUtils.copyProperties(user, vo);
            return vo;
        }).collect(Collectors.toList());
        //返回分页的对象
        PageVO<HrVO> hrVOPageVO = new PageVO<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal(), hrVOList);
        return ResponseResult.OK.put(hrVOPageVO);
    }
}
