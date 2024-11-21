package weilai.team.officialWebSiteApi.service.recruit.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.resource.ResourceUrlProvider;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitClass;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitFormDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitClassMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lzw
 * @date 2024/11/11 15:05
 * @description 作用：招新的报名相关业务实现
 */
@Service
public class RecruitRegisterServiceImpl implements RecruitRegisterService {

    /*
         注入招新用户的mapper
     */
    @Autowired
    private RecruitMapper recruitMapper;

    /*
         注入招新班级mapper
     */
    @Autowired
    private RecruitClassMapper recruitClassMapper;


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


    @Transactional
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
        String qqNumber = recruitFormDTO.getQqNumber();
        MultipartFile file = recruitFormDTO.getFile();
        if (!sex.matches(Values.SEX_FORMAT)) {
            LogUtil.info("性别----请求的参数格式不对");
            return ResponseResult.SEX_IS_NOT_VALID;
        }
        if (!studentId.matches(Values.STUDENT_ID_FORMAT)) {
            LogUtil.info("学号----请求的参数格式不对");
            return ResponseResult.STUDENT_ID_IS_NOT_VALID;
        }
        if (!email.matches(Values.EMAIL_FORMAT)) {
            return ResponseResult.EMAIL_FORMAT_ERROR;
        }
        //判断验证码是否正确，获取redis里面的验证码
        String redisCode = redisUtil.getRedisString(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email);
        if (!StringUtils.equals(redisCode, code)) {
            LogUtil.info("获取到的：" + redisCode + "  用户输入的：" + code);
            //返回验证码错误的信息
            return ResponseResult.EMAIL_CAPTCHA_FILE;
        }
        //2.进行对象的复制，将前端传过来的DTO复制为DO
        RecruitUser recruitUser = new RecruitUser();
        BeanUtils.copyProperties(recruitFormDTO, recruitUser);
        LogUtil.info("复制后的对象为：" + recruitUser);
        //3.判断是不是已经报过名了
        // 3.1.构建条件
        LambdaQueryWrapper<RecruitUser> wrapper = new QueryWrapper<RecruitUser>().lambda()
                //邮箱和学号或者qq号已经存在，说明就是报名过了
                .eq(RecruitUser::getEmail, email)
                .or()
                .eq(RecruitUser::getStudentId, studentId)
                .or()
                .eq(RecruitUser::getQqNumber, qqNumber);
        //3.2判断是否已经报名
        if (recruitMapper.exists(wrapper)) {
            LogUtil.info(email + "已经报名过了");
            return ResponseResult.ALREADY_REGISTER;
        }
        //4.判断是不是word文件,提交信息到数据库
        if (ObjectUtils.isEmpty(file) || file.isEmpty() || !FileUtil.isExpectedFileType(file, FileTypeEnum.WORD)) {
            LogUtil.info("文件为空或文件类型不正确");
            return ResponseResult.FILE_TYPE_ERROR;
        }
        //将word文件转化为pdf
        MultipartFile multipartFile = FileUtil.wordToPdf(file);
        if (ObjectUtils.isEmpty(multipartFile)) {
            return ResponseResult.SERVICE_ERROR;
        }
        String fileUrl = fileService.uploadFile(multipartFile, FileDirEnum.RECRUIT);
        //判断是否上传成功
        if (StringUtils.isEmpty(fileUrl)) {
            return ResponseResult.SERVICE_ERROR;
        }
        recruitUser.setFileUrl(fileUrl);
        recruitMapper.insert(recruitUser);
        //将信息保存到数据库里面
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> sendCaptcha(String email) {
        //1.判断邮箱是否为空,是不是合法的邮箱
        if (StringUtils.isEmpty(email) || !email.matches(Values.EMAIL_FORMAT)) {
            LogUtil.info("邮箱为空 或 邮箱格式不正确");
            return ResponseResult.EMAIL_FORMAT_ERROR;
        }
        //判断验证码是否过期
        String isExistenceCode = redisUtil.getRedisString(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email);
        if (StringUtils.isNotEmpty(isExistenceCode)) {
            return ResponseResult.EMAIL_CAPTCHA_FOUND;
        }
        //发送并获取验证码
        String code = EmailUtil.getCode(email, javaMailSender);
        //存入redis中，以 Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email为键，验证码为值，设置验证码为 1 分钟
        redisUtil.setRedisStringWithOutTime(Values.REDIS_RECRUIT_CAPTCHA_PREFIX + email, code, Values.REDIS_RECRUIT_EXPIRE_TIME);
        LogUtil.info("验证码发送成功，为" + code);
        return ResponseResult.EMAIL_CAPTCHA_SEND_SUCCESS;
    }

    @Override
    public ResponseResult<?> listAllClass() {
        //TO DO 优化，从redis里查询
        //先构建Wrapper对象
        LambdaQueryWrapper<RecruitClass> wrapper = new QueryWrapper<RecruitClass>()
                .lambda().eq(RecruitClass::getIsDeleted, 0)
                .select(RecruitClass::getClazz);
        //查询所有班级
        List<String> clazzList = recruitClassMapper.selectObjs(wrapper).stream()
                .map(Object::toString)
                .collect(Collectors.toList());
        return ResponseResult.OK.put(clazzList);
    }
}
