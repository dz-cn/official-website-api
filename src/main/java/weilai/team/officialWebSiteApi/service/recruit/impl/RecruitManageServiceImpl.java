package weilai.team.officialWebSiteApi.service.recruit.impl;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitGrade;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.PageDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.UpdateInfoDTO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.PageVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.RecruitResultExcelVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.RecruitUserVO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.InterviewStatueEnum;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitGradeMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitManageService;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static weilai.team.officialWebSiteApi.entity.recruit.enums.MysqlConstant.IS_NOT_DELETED;

/**
 * @author lzw
 * @date 2024/11/11 15:07
 * @description 作用：招新的管理相关业务实现
 */
@Service
public class RecruitManageServiceImpl implements RecruitManageService {


    @Resource
    private RecruitMapper recruitMapper;


    @Resource
    private RecruitGradeMapper recruitGradeMapper;

    // 定义一个 DateTimeFormatter，用于解析从前端发送的时间字符串
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO) {
        LocalDate startTime = null, endTime = null;
        //获取到前端传来的时间字符串 （2023-02-21 - 2023-02-24）
        String dateString = recruitQueryDTO.getDateString();
        if (StringUtils.isNotEmpty(dateString)) {
            //将时间字符串分割成开始时间和结束时间
            //因为前端的时间格式可能会有错误，所以需要捕获异常
            try {
                String[] split = dateString.split(" - ");
                startTime = LocalDate.parse(split[0], dateTimeFormatter);
                endTime = LocalDate.parse(split[1], dateTimeFormatter);
            } catch (Exception e) {
                LogUtil.Error("时间格式错误！", e);
                return ResponseResult.TIME_FORMAT_ERROR;
            }
        }
        LambdaQueryWrapper<RecruitUser> queryWrapper = new QueryWrapper<RecruitUser>().lambda()
                .eq(RecruitUser::getIsDeleted, IS_NOT_DELETED)
                //该语句放在最前面
                .between(dateString != null,RecruitUser::getCreateTime, startTime, endTime)
                .eq(recruitQueryDTO.getStatus() != null, RecruitUser::getStatus, recruitQueryDTO.getStatus())
                .like(recruitQueryDTO.getCondition() != null, RecruitUser::getName, recruitQueryDTO.getCondition())
                .or()
                .like(recruitQueryDTO.getCondition() != null, RecruitUser::getQqNumber, recruitQueryDTO.getCondition())
                .or()
                .like(recruitQueryDTO.getCondition() != null, RecruitUser::getEmail, recruitQueryDTO.getCondition())
                .or()
                .like(recruitQueryDTO.getCondition() != null, RecruitUser::getStudentId, recruitQueryDTO.getCondition())
                .eq(recruitQueryDTO.getGrade() != null, RecruitUser::getGrade, recruitQueryDTO.getGrade())
                .eq(recruitQueryDTO.getSex() != null, RecruitUser::getSex, recruitQueryDTO.getSex())
                .eq(recruitQueryDTO.getClazz() != null, RecruitUser::getClazz, recruitQueryDTO.getClazz())
                .select();
        //创建分页的page对象，设置分页的参数,在set方法中指定，当参数为null时，默认是第一页和10条数据
        Page<RecruitUser> page = new Page<>(recruitQueryDTO.getPageDTO().getPageNo(),recruitQueryDTO.getPageDTO().getPageSize());
        //使用mybatis的BaseMapper进行查询
        Page<RecruitUser> recruitUserPage = recruitMapper.selectPage(page, queryWrapper);
        List<RecruitUser> records = recruitUserPage.getRecords();
        //将结果转换为vo对象返回
        List<RecruitUserVO> collect = records.stream().map(recruitUser -> {
            RecruitUserVO recordVO = new RecruitUserVO();
            BeanUtils.copyProperties(recruitUser, recordVO);
            return recordVO;
        }).collect(Collectors.toList());
        PageVO<RecruitUserVO> pageVO = new PageVO<>(recruitUserPage.getCurrent(), recruitUserPage.getSize(), recruitUserPage.getTotal(), collect);
        return ResponseResult.OK.put(pageVO);
    }

    @Override
    public ResponseResult<?> updateRecruitUserStatus(Integer[] ids, Integer interviewStatus) {
//        LogUtil.info("前端的状态修改是" + interviewStatus);
//        //进行转态的判断，是不是所需要的参数
//        if (interviewStatus >= 0 && interviewStatus <= 6) {
//            LambdaUpdateWrapper<RecruitUser> updateWrapper = new UpdateWrapper<RecruitUser>()
//                    .lambda()
//                    .in(ids != null, RecruitUser::getId, ids)
//                    .set(RecruitUser::getInterviewStatus, interviewStatus);
//            //第一个参数可以不写，因为update方法第一个参数是实体类，第二个参数是条件
//            recruitMapper.update(null, updateWrapper);
//            return ResponseResult.OK;
//        }
        return ResponseResult.INTERVIEW_STATUS_ERROR;
    }

    @Override
    public ResponseResult<?> resultExport(HttpServletResponse response) {
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setCharacterEncoding("utf-8");
//        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
//        String fileName = "录取结果.xlsx";
//        try {
//            // 设置响应头，使浏览器弹出下载框
//            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
//
//            //查询数据
//            LambdaQueryWrapper<RecruitUser> lambdaQueryWrapper = new QueryWrapper<RecruitUser>()
//                    .lambda()
//                    .select(RecruitUser::getName, RecruitUser::getClazz, RecruitUser::getUpdateTime, RecruitUser::getInterviewStatus)
//                    .eq(RecruitUser::getInterviewStatus, InterviewStatueEnum.INTERVIEW_PASS.getCode())
//                    .or()
//                    .eq(RecruitUser::getInterviewStatus, InterviewStatueEnum.WAIT_SECOND_INTERVIEW.getCode())
//                    .or()
//                    .eq(RecruitUser::getInterviewStatus, InterviewStatueEnum.ELIMINATED.getCode())
//                    //升序排序
//                    .orderByAsc(RecruitUser::getInterviewStatus);
//            List<RecruitUser> recruitUserList = recruitMapper.selectList(lambdaQueryWrapper);
//            List<RecruitResultExcelVO> resultList = new ArrayList<>();
//            recruitUserList.forEach(recruitResult -> {
//                //面试的状态
//                String interviewStatus = "";
//                Integer status = recruitResult.getInterviewStatus();
//                if (status.equals(InterviewStatueEnum.INTERVIEW_PASS.getCode())) {
//                    interviewStatus = InterviewStatueEnum.INTERVIEW_PASS.getMessage();
//                } else if (status.equals(InterviewStatueEnum.WAIT_SECOND_INTERVIEW.getCode())) {
//                    interviewStatus = InterviewStatueEnum.WAIT_SECOND_INTERVIEW.getMessage();
//                } else {
//                    interviewStatus = InterviewStatueEnum.ELIMINATED.getMessage();
//                }
//                LocalDateTime updateTime = recruitResult.getUpdateTime();
//                resultList.add(new RecruitResultExcelVO(recruitResult.getName(), recruitResult.getClazz(), updateTime.toString().substring(0, 10), interviewStatus));
//            });
//
//            // 使用EasyExcel写入到输出流
//            EasyExcel.write(response.getOutputStream(), RecruitResultExcelVO.class).sheet("模板").doWrite(resultList);
//            return null;
//        } catch (Exception e) {
//            LogUtil.Error("导出失败！", e);
//            return null;
//        }
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> getResume(String id) {
        // TO DO 可以改进为redis查询pdf
        LambdaQueryWrapper<RecruitUser> queryWrapper = new QueryWrapper<RecruitUser>()
                .lambda()
                .eq(RecruitUser::getId, id)
                .select(RecruitUser::getFileUrl);
        RecruitUser recruitUser = recruitMapper.selectOne(queryWrapper);
        return ResponseResult.OK.put(recruitUser.getFileUrl());
    }

    @Override
    public ResponseResult<?> listAllGrade(PageDTO pageDTO) {
        Page<RecruitGrade> recruitGradePage = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        LambdaQueryWrapper<RecruitGrade> queryWrapper = new QueryWrapper<RecruitGrade>()
                .lambda()
                .orderByAsc(RecruitGrade::getCreateTime);
        Page<RecruitGrade> recruitGradeList = recruitGradeMapper.selectPage(recruitGradePage, queryWrapper);
        PageVO<RecruitGrade> recruitGradePageVO = new PageVO<>(recruitGradePage.getCurrent(), recruitGradeList.getPages(), recruitGradePage.getTotal(), recruitGradeList.getRecords());
        return ResponseResult.OK.put(recruitGradePageVO);
    }

    @Override
    public ResponseResult<?> updateInfo(UpdateInfoDTO updateInfoDTO) {
        if (ObjectUtils.isEmpty(updateInfoDTO) || updateInfoDTO.getId() == null){
            return ResponseResult.INTERVIEW_ID_NOT_BE_NULL;
        }
        String studentId = updateInfoDTO.getStudentId();
        String grade = updateInfoDTO.getGrade();
        String clazz = updateInfoDTO.getClazz();
        String sex = updateInfoDTO.getSex();
        String qq = updateInfoDTO.getQq();
        String email = updateInfoDTO.getEmail();
        String name = updateInfoDTO.getName();

        LambdaUpdateWrapper<RecruitUser> updateWrapper = new UpdateWrapper<RecruitUser>()
               .lambda()
                .eq(RecruitUser::getId, updateInfoDTO.getId())
                .set(studentId != null ,RecruitUser::getStudentId, studentId)
                .set(email != null ,RecruitUser::getEmail, email)
                .set(grade != null ,RecruitUser::getGrade, grade)
                .set(clazz != null ,RecruitUser::getClazz, clazz)
                .set(sex != null ,RecruitUser::getSex, sex)
                .set(qq != null ,RecruitUser::getQqNumber, qq)
                .set(name != null ,RecruitUser::getName, name);
        recruitMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteRecruitUser(Integer id) {
        LambdaUpdateWrapper<RecruitUser> updateWrapper = new UpdateWrapper<RecruitUser>()
                .lambda()
                .eq(RecruitUser :: getId, id)
                .set(RecruitUser::getIsDeleted, 1);
        recruitMapper.update(null, updateWrapper);
        return ResponseResult.OK;
    }

}
