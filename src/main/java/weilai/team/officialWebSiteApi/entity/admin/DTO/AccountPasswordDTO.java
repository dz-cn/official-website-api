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

    @ApiModelProperty("用户名/邮箱")
    private String account;

    @ApiModelProperty("密码")
    private String password;
}
