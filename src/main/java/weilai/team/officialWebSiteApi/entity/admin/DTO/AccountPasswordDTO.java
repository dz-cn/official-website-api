package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ClassName:UsernamePasswordDTO
 * @Author:独酌
 * @Create:2024/11/11 11:55
 */
@Data
public class AccountPasswordDTO {

    @ApiModelProperty(value = "用户名/邮箱",required = true)
    private String account;

    @ApiModelProperty(value = "密码",required = true)
    private String password;
}
