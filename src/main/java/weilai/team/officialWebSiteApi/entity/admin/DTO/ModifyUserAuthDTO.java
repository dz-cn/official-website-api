package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ClassName:ModifyUserAuthDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/3 15:51
 */
@Data
public class ModifyUserAuthDTO {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("权限")
    private Integer[] authority;
}
