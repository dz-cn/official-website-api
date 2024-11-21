package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * ClassName:UpdateUserInfoDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/14 15:53
 */
@Data
public class UpdateUserInfoDTO {

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "性别")
    private String sex;

    @ApiModelProperty(value = "班级")
    private String clazz;

    @ApiModelProperty(value = "年级")
    private String grade;

    @ApiModelProperty(value = "组别")
    private String group;

    @ApiModelProperty(value = "方向")
    private String direction;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "头像")
    private MultipartFile headPortrait;

    @ApiModelProperty(value = "QQ号")
    private String qq;

    @ApiModelProperty(value = "毕业去向")
    private String graduationDestination;

    @ApiModelProperty(value = "个性签名")
    private String userDestination;

    @ApiModelProperty(value = "生活照片[数据类型暂时不确定]")
    private List<MultipartFile> lifePhoto;
}
