package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ClassName:FindPasswordDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 8:59
 */
@Data
public class FindPasswordDTO {

    @ApiModelProperty(value = "邮箱",required = true)
    private String email;

    @ApiModelProperty(value = "验证码",required = true)
    private String code;

    @ApiModelProperty(value = "新密码",required = true)
    private String newPassword;
}
