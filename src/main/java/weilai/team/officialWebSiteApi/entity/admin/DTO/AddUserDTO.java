package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ClassName:AddUserDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/4 17:07
 */
@Data
public class AddUserDTO {

    @ApiModelProperty(value = "用户名",required = true)
    private String name;

    @ApiModelProperty(value = "学号",required = true)
    private String studyId;

    @ApiModelProperty(value = "邮箱",required = true)
    private String email;

    @ApiModelProperty(value = "性别",required = true)
    private String sex;

    @ApiModelProperty(value = "年级",required = true)
    private String grade;

    @ApiModelProperty(value = "班级(计科231)",required = true)
    private String clazz;

    @ApiModelProperty(value = "组别",required = true)
    private String group;

    @ApiModelProperty(value = "电话",required = true)
    private String phone;

    @ApiModelProperty(value = "QQ",required = true)
    private String QQ;
}
