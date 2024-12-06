package weilai.team.officialWebSiteApi.service.recruit.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitInterview;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.HrVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.PageVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.RecruitInterviewVO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.InterviewStatueEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitInterviewMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static weilai.team.officialWebSiteApi.entity.recruit.enums.MysqlConstant.*;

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

    @Resource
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
//        if (userId == null || interviewStatus == null || StringUtils.isBlank(interviewComment)) {
//            return ResponseResult.PARAM_IS_NULL_OR_EMPTY;
//        }
//
//        LambdaUpdateWrapper<RecruitInterview> updateWrapper = new UpdateWrapper<RecruitInterview>()
//                .lambda()
//                .eq(RecruitInterview::getUserId, userId);
//        if (interviewStatus.equals(InterviewStatueEnum.WAIT_INTERVIEW.getCode())) {
//            //代表一面
//            updateWrapper.set(RecruitInterview::getFirstComment, interviewComment);
//        } else if (interviewStatus.equals(InterviewStatueEnum.WAIT_SECOND_INTERVIEW.getCode())) {
//            //代表二面
//            updateWrapper.set(RecruitInterview::getFirstComment, interviewComment);
//        } else {
//            return ResponseResult.INTERVIEW_STATUS_NOT_EXIST;
//        }
//        recruitInterviewMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> listAllInterview(RecruitInterviewDTO interviewDTO) {
        //面试的状态（-1查询全部，0查询待我面试，1待反馈；2已录取；3未录取）
        Page<RecruitUser> recruitInterviewPage = new Page<>(interviewDTO.getPageDTO().getPageNo(), interviewDTO.getPageDTO().getPageSize());
        LambdaQueryWrapper<RecruitInterview> wrapper = new QueryWrapper<RecruitInterview>().lambda();
        Integer interviewStatus = interviewDTO.getStatus();
        if (interviewStatus < ALL_INTERVIEW || interviewStatus > NOT_ADMIT){
            return ResponseResult.INTERVIEW_PARAM_ILLEGAL;
        }
        //设置必要的查询参数
        wrapper.like(StringUtils.isNotBlank(interviewDTO.getName()), RecruitInterview::getName, interviewDTO.getName())
                .eq(StringUtils.isNotBlank(interviewDTO.getGrade()), RecruitInterview::getGrade, interviewDTO.getGrade())
                .eq(interviewDTO.getRound() != null, RecruitInterview::getRound, interviewDTO.getRound());
        //获取面试的状态
        if (interviewStatus.equals(WAIT_MY_INTERVIEW)){
            //查询待我面试的数据
        }else if (interviewStatus.equals(ALL_INTERVIEW)){
            //查询全部的数据
        }else {
            wrapper.eq(RecruitInterview::getInterviewStatus, interviewStatus);
        }
        //联表查询用户的数据
        IPage<RecruitInterviewVO> page = recruitMapper.selectMyPage(recruitInterviewPage, wrapper);
        PageVO<RecruitInterviewVO> pageVO = new PageVO<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
        return ResponseResult.OK.put(pageVO);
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
