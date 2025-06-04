package weilai.team.officialWebSiteApi.service.recruit.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mysql.cj.log.Log;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.config.MinioConfigProperties;
import weilai.team.officialWebSiteApi.controller.admin.LoginController;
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
import javax.annotation.Resource;
import java.util.List;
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
    @Resource
    private RecruitMapper recruitMapper;

    /*
         注入招新班级mapper
     */
    @Resource
    private RecruitClassMapper recruitClassMapper;


    /*
         注入文件上传服务
     */
    @Resource
    private FileService fileService;

    /*
         注入redis的工具类
     */
    @Resource
    private RedisUtil redisUtil;

    /*
         注入邮件发送工具类
     */
    @Resource
    private JavaMailSender javaMailSender;
    @Autowired
    private MinioUtil minioUtil;



    @Transactional
    @Override
    public ResponseResult<?> recruitRegister(RecruitFormDTO recruitFormDTO, MultipartFile file) {
        //1.先进行参数校验
        if (ObjectUtils.isEmpty(recruitFormDTO)) {
            return ResponseResult.PARAM_IS_NOT_VALID;
        }
        String sex = recruitFormDTO.getSex();
        String email = recruitFormDTO.getEmail();
        String studentId = recruitFormDTO.getStudentId();
        String code = recruitFormDTO.getCode();
        if (!sex.matches(Values.SEX_FORMAT)) {
            return ResponseResult.SEX_IS_NOT_VALID;
        }
        if (!studentId.matches(Values.STUDENT_ID_FORMAT)) {
            return ResponseResult.STUDENT_ID_IS_NOT_VALID;
        }
        if (!email.matches(Values.EMAIL_FORMAT)) {
            return ResponseResult.EMAIL_FORMAT_ERROR;
        }
        //判断是不是word文件
        if (ObjectUtils.isEmpty(file) || file.isEmpty() || !FileUtil.isExpectedFileType(file, FileTypeEnum.WORD)) {
            return ResponseResult.FILE_TYPE_ERROR;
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
                //学号已经存在，说明就是报名过了
                .eq(RecruitUser::getStudentId, studentId)
                .or()
                //邮箱已经存在，说明就是报名过了
                .eq(RecruitUser::getEmail, email);


        //3.2判断是否已经报名
        if (recruitMapper.exists(wrapper)) {
            return ResponseResult.ALREADY_REGISTER;
        }

        //判断文件的大小是不是符合要求
        if (!FileUtil.isExpectedFileSize(file, Values.RECRUIT_FILE_MAX_SIZE)){
            return ResponseResult.FILE_SIZE_ERROR;
        }
        String fileUrl = FileUtil.uploadFile(file, studentId, "docx");
        //判断是否上传成功
        if (StringUtils.isEmpty(fileUrl)) {
            return ResponseResult.FILE_UPLOAD_FAIL;
        }
        String pdfPath = fileUrl.substring(0, fileUrl.lastIndexOf(".")) + ".pdf";
        FileUtil.converter(fileUrl,pdfPath);
        //获取当前的时间错
        long time = System.currentTimeMillis();
        String minioUrl = minioUtil.uploadFile(pdfPath, studentId + "_" + time);
        if(minioUrl == null){
            return ResponseResult.FILE_UPLOAD_FAIL;
        }
        recruitUser.setFileUrl(minioUrl);
        LogUtil.info(recruitUser.toString());

        recruitMapper.insert(recruitUser);
        LogUtil.info(pdfPath);
        FileUtil.deleteFile(pdfPath);
        FileUtil.deleteFile(fileUrl);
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
