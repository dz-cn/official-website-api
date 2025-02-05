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
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitCommentDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ScheduleInterviewDTO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.HrVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.PageVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.RecruitInterviewVO;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitInterviewMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitInterviewService;
import weilai.team.officialWebSiteApi.util.DateUtil;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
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
    private UserUtil userUtil;

    @Resource
    private RecruitMapper recruitMapper;



    @Override
    public ResponseResult<?> scheduleInterviewer(ScheduleInterviewDTO scheduleInterviewDTO) {
        RecruitInterview recruitInterview = new RecruitInterview();
        if (scheduleInterviewDTO.getRound() != 1 && scheduleInterviewDTO.getRound() != 2) {
            return ResponseResult.ROUND_NOT_EXIST;
        }
        BeanUtils.copyProperties(scheduleInterviewDTO, recruitInterview);
        //修改面试的状态
        LambdaUpdateWrapper<RecruitInterview> updateWrapper = new UpdateWrapper<RecruitInterview>()
                .lambda()
                .eq(RecruitInterview::getId, recruitInterview.getId())
                .set(StringUtils.isNotBlank(scheduleInterviewDTO.getInterviewTime()), RecruitInterview::getInterviewTime, scheduleInterviewDTO.getInterviewTime())
                .set(StringUtils.isNotBlank(scheduleInterviewDTO.getPlace()), RecruitInterview::getPlace, scheduleInterviewDTO.getPlace())
                .set(scheduleInterviewDTO.getFirstHr() != null, RecruitInterview::getFirstHr, scheduleInterviewDTO.getFirstHr())
                .set(scheduleInterviewDTO.getSecondHr() != null, RecruitInterview::getSecondHr, scheduleInterviewDTO.getSecondHr())
                .set(scheduleInterviewDTO.getThirdHr() != null, RecruitInterview::getThirdHr, scheduleInterviewDTO.getThirdHr())
                .set(scheduleInterviewDTO.getRound() != null, RecruitInterview::getRound, scheduleInterviewDTO.getRound());
        recruitInterviewMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> insertComment(RecruitCommentDTO recordDTO) {
        Long id = recordDTO.getId();
        Integer status = recordDTO.getStatus();
        Integer round = recordDTO.getRound();
        String comment = recordDTO.getComment();
        if (id == null || status == null || StringUtils.isBlank(comment)) {
            return ResponseResult.PARAM_IS_NULL_OR_EMPTY;
        }
        if (status < WAIT_FEEDBACK || status > NOT_ADMIT) {
            return ResponseResult.STATUS_NOT_FOUND;
        }
        if (round != null && !round.equals(0) && !round.equals(1)) {
            return ResponseResult.ROUND_NOT_EXIST;
        }
        LambdaUpdateWrapper<RecruitInterview> updateWrapper = new UpdateWrapper<RecruitInterview>()
                .lambda()
                .eq(RecruitInterview::getId, id)
                .set(RecruitInterview::getComment, comment)
                .set(RecruitInterview::getInterviewStatus, status)
                .set(round != null, RecruitInterview::getRound, round);
        //更新recruitUser表中的时间
        recruitMapper.update(null, new UpdateWrapper<RecruitUser>().lambda().eq(RecruitUser::getId, recordDTO.getUserId()).set(RecruitUser::getUpdateTime, LocalDateTime.now()));
        recruitInterviewMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> listAllInterview(RecruitInterviewDTO interviewDTO, HttpServletRequest request) {
        Integer interviewStatus = interviewDTO.getStatus();
        if (interviewStatus < ALL_INTERVIEW || interviewStatus > NOT_ADMIT) {
            return ResponseResult.INTERVIEW_PARAM_ILLEGAL;
        }

        LambdaQueryWrapper<RecruitInterview> wrapper = new QueryWrapper<RecruitInterview>().lambda();
        //设置必要的查询参数
        wrapper.like(StringUtils.isNotBlank(interviewDTO.getName()), RecruitInterview::getName, interviewDTO.getName())
                .eq(StringUtils.isNotBlank(interviewDTO.getGrade()), RecruitInterview::getGrade, interviewDTO.getGrade())
                .eq(interviewDTO.getRound() != null, RecruitInterview::getRound, interviewDTO.getRound());

        String date = interviewDTO.getDate();

        if (StringUtils.isNotBlank(date)) {
            try {
                Long dateLong = DateUtil.getDateLong(date);
            } catch (Exception e) {
                LogUtil.Error("日期格式错误", e);
                return ResponseResult.TIME_FORMAT_ERROR;
            }
        }
        //面试的状态（-1查询全部，0查询待我面试，1待反馈；2已录取；3未录取）
        //获取面试的状态
        if (interviewStatus.equals(WAIT_MY_INTERVIEW)) {
            //查询待我面试的数据
            User userInfo = userUtil.getUserInfo(request);
            LogUtil.info("当前登录用户的信息是" + userInfo);
            Long id = userInfo.getId();
            wrapper.eq(RecruitInterview::getFirstHr, id)
                    .or()
                    .eq(RecruitInterview::getSecondHr, id)
                    .or()
                    .eq(RecruitInterview::getThirdHr, id);
        } else if (interviewStatus.equals(ALL_INTERVIEW)) {
            //查询全部的数据，不用设置条件，就是查询的全部
        } else {
            wrapper.eq(RecruitInterview::getInterviewStatus, interviewStatus);
        }

        if (interviewDTO.getPageDTO() != null) {
            Page<RecruitInterview> recruitInterviewPage = new Page<>(interviewDTO.getPageDTO().getPageNo(), interviewDTO.getPageDTO().getPageSize());
            IPage<RecruitInterviewVO> page = recruitInterviewMapper.selectMyPage(recruitInterviewPage, wrapper);
            PageVO<RecruitInterviewVO> pageVO = new PageVO<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
            return ResponseResult.OK.put(pageVO);
        }
        //联表查询用户的数据
        List<RecruitInterviewVO> list = recruitInterviewMapper.selectMyList(wrapper);
        return ResponseResult.OK.put(list);
    }


    @Override
    public ResponseResult<?> listAllHr(PageDTO pageDTO, String name) {
        Page<User> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        //查询面试官的id、姓名、头像
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                .lambda()
                .eq(User::getIsInterview, IS_HR)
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

    @Override
    public ResponseResult<?> getComment(Integer id) {
        LambdaQueryWrapper<RecruitInterview> wrapper = new QueryWrapper<RecruitInterview>()
                .lambda()
                .eq(RecruitInterview::getId, id)
                .select(RecruitInterview::getComment);
        RecruitInterview recruitInterview = recruitInterviewMapper.selectOne(wrapper);
        if (recruitInterview == null) {
            return ResponseResult.INTERVIEW_NOT_FOUND;
        }
        return ResponseResult.OK.put(recruitInterview.getComment());
    }
}
