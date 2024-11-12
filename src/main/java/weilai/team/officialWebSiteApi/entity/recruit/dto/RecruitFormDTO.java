package weilai.team.officialWebSiteApi.entity.recruit.dto;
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
    @ApiModelProperty("姓名")
    private String name;
    /*
    班级
     */
    private String clazz;

    /*
    学号
     */
    private String studentId;

    /*
    学号
     */
    private String sex;

    /*
    qq号
     */
    private String qqNumber;

    /*
    邮箱
     */
    private String email;

    /*
    上传的word文件报名表
     */
    private MultipartFile file;

}
