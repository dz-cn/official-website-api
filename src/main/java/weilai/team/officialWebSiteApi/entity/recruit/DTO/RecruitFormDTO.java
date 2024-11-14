package weilai.team.officialWebSiteApi.entity.recruit.DTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author lzw
 * @date 2024/11/11 22:38
 * @description 作用：招新报名的表单
 */
@Data
@ApiModel("招新的表单")
public class RecruitFormDTO {

    /*
    姓名
     */
    @ApiModelProperty(value = "姓名",required = true)
    private String name;
    /*
    班级
     */
    @ApiModelProperty(value = "班级",required = true)
    private String clazz;

    /*
    学号
     */
    @ApiModelProperty(value = "学号11位",required = true)
    private String studentId;

    /*
    学号
     */
    @ApiModelProperty(value = "性别男或女",required = true)
    private String sex;

    /*
    qq号
     */
    @ApiModelProperty(value = "qq号码",required = true)
    private String qqNumber;

    /*
    邮箱
     */
    @ApiModelProperty(value = "邮箱",required = true)
    private String email;

    /*
    上传的word文件报名表
     */
    @ApiModelProperty(value = "报名的word文件",required = true)
    private MultipartFile file;

    /*
    验证码
     */
    @ApiModelProperty(value = "验证码",required = true)
    private String code;

}
