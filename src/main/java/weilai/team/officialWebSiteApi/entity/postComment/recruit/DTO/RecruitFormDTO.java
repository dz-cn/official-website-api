package weilai.team.officialWebSiteApi.entity.postComment.recruit.DTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lzw
 * @date 2024/11/11 22:38
 * @description 作用：招新报名的表单
 */
@Data
@ApiModel("招新的表单")
@AllArgsConstructor
@NoArgsConstructor
public class RecruitFormDTO {

    /*
    姓名
     */
    @ApiModelProperty(value = "姓名", required = true)
    @NotBlank(message = "姓名不能为空")
    private String name;

    /*
    班级
     */
    @ApiModelProperty(value = "班级(下拉框选择)", required = true)
    @NotBlank(message = "班级不能为空")
    private String clazz;

    /*
    学号
     */
    @ApiModelProperty(value = "学号11位", required = true)
    @NotBlank(message = "学号不能为空")
    private String studentId;

    /*
    性别男或女
     */
    @ApiModelProperty(value = "性别男或女", required = true)
    @NotBlank(message = "性别不能为空")
    private String sex;

    /*
    qq号
     */
    @ApiModelProperty(value = "qq号码", required = true)
    @NotBlank(message = "QQ号码不能为空")
    private String qqNumber;

    /*
    邮箱
     */
    @ApiModelProperty(value = "邮箱", required = true)
    @NotBlank(message = "邮箱不能为空")
    private String email;

    /*
    上传的word文件报名表
     */
    @ApiModelProperty(value = "报名的word文件(.docx格式,大小暂未限制)", required = true,dataType = "MultipartFile")
    @NotNull(message = "报名的word文件不能为空")
    private MultipartFile file;

    /*
    验证码
     */
    @ApiModelProperty(value = "验证码", required = true)
    @NotBlank(message = "验证码不能为空")
    private String code;
}
