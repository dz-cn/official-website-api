package weilai.team.officialWebSiteApi.service.recruit.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import weilai.team.officialWebSiteApi.entity.admin.VO.EmailCodeVO;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitFormDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.InterviewStatueEnum;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.admin.LoginService;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.*;

/**
 * @author lzw
 * @date 2024/11/11 15:05
 * @description 作用：招新的报名相关业务实现
 */
@Service
public class RecruitRegisterServiceImpl implements RecruitRegisterService {

    /*
         注入mapper
     */
    @Autowired
    private RecruitMapper recruitMapper;
    /*
         注入文件上传服务
     */
    @Autowired
    private FileService fileService;

    /*
         注入redis的工具类
     */
    @Autowired
    private RedisUtil redisUtil;

    /*
         注入邮件发送工具类
     */
    @Autowired
    private JavaMailSender javaMailSender;


    @Override
    public ResponseResult<?> recruitRegister(RecruitFormDTO recruitFormDTO) {
        LogUtil.info("前端传来数据：" + recruitFormDTO);
        //1.先进行参数校验
        if (ObjectUtils.isEmpty(recruitFormDTO)) {
            LogUtil.info("请求的参数为空");
            return ResponseResult.PARAM_IS_NOT_VALID;
        }
        String sex = recruitFormDTO.getSex();
        String email = recruitFormDTO.getEmail();
        String studentId = recruitFormDTO.getStudentId();
        String code = recruitFormDTO.getCode();
        if (sex.matches(Values.SEX_FORMAT) || studentId.matches(Values.STUDENT_ID_FORMAT) || StringUtils.isEmpty(code)) {
            LogUtil.info("性别/学号/验证码----请求的参数格式不对");
            return ResponseResult.PARAM_IS_NOT_VALID;
        }
        //判断验证码是否正确，获取redis里面的验证码
        String redisCode = redisUtil.getRedisString(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email);
        if (!StringUtils.equals(redisCode, code)) {
            //返回验证码错误的信息
            return ResponseResult.EMAIL_CAPTCHA_FILE;
        }
        //2.进行对象的复制，将前端传过来的DTO复制为DO
        RecruitUser recruitUser = new RecruitUser();
        BeanUtils.copyProperties(recruitFormDTO, recruitUser);
        //3.判断是不是已经报过名了
        // 3.1.构建条件
        LambdaQueryWrapper<RecruitUser> wrapper = new QueryWrapper<RecruitUser>().lambda()
                //报名的状态不是待安排的话，说明就是报名过了
                .ne(RecruitUser::getInterviewStatus, InterviewStatueEnum.WAIT_ARRANGE)
                .eq(RecruitUser::getEmail, email);
        //3.2判断是否已经报名
        if (recruitMapper.exists(wrapper)) {
            return ResponseResult.ALREADY_REGISTER;
        }
        //4.开始上传word文件,提交信息到数据库
        ResponseResult<?> uploadResponseResult = fileService.uploadFile(recruitFormDTO.getFile(), FileTypeEnum.WORD, FileDirEnum.RECRUIT_DIR);
        String fileUrl = (String) uploadResponseResult.getData();
        recruitUser.setFileUrl(fileUrl);
        recruitMapper.insert(recruitUser);
        //将信息保存到数据库里面
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> sendCaptcha(String email) {
        //1.判断邮箱是否为空,是不是合法的邮箱
        if (StringUtils.isEmpty(email) || !email.matches(Values.EMAIL_FORMAT)){
            LogUtil.info("邮箱为空 或 邮箱格式不正确");
            return ResponseResult.EMAIL_FORMAT_ERROR;
        }
        //判断验证码是否过期
        String isExistenceCode = redisUtil.getRedisString(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email);
        if(StringUtils.isNotEmpty(isExistenceCode)){
            return ResponseResult.EMAIL_CAPTCHA_FOUND;
        }
        //发送并获取验证码
        String code = EmailUtil.getCode(email,javaMailSender);
        EmailCodeVO emailCode = new EmailCodeVO(code);
        //存入redis中，以 Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email为键，验证码为值，设置验证码为 1 分钟
        redisUtil.setRedisStringWithOutTime(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email,code,Values.REDIS_RECRUIT_EXPIRE_TIME);
        return ResponseResult.EMAIL_CAPTCHA_SEND_SUCCESS.put(emailCode);
    }
}
