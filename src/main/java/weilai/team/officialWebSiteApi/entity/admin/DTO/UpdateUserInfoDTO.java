package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ClassName:UpdateUserInfoDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/14 15:53
 */
@Data
public class UpdateUserInfoDTO {

    @ApiModelProperty(value = "邮箱",required = true)
    private String email;

    @ApiModelProperty(value = "姓名",required = true)
    private String name;

    @ApiModelProperty(value = "性别",required = true)
    private String sex;

    @ApiModelProperty(value = "班级",required = true)
    private String clazz;

    @ApiModelProperty(value = "年级",required = true)
    private String grade;

    @ApiModelProperty(value = "组别",required = true)
    private String group;

    @ApiModelProperty(value = "方向",required = true)
    private String direction;

    @ApiModelProperty(value = "头像",required = true)
    private String headPortrait;

    @ApiModelProperty(value = "手机号",required = true)
    private String phone;

    @ApiModelProperty(value = "QQ号",required = true)
    private String qq;

    @ApiModelProperty(value = "毕业去向",required = true)
    private String graduationDestination;

    @ApiModelProperty(value = "生活照片[数据类型暂时不确定]",required = true)
    private String lifePhoto;
}
