package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Service;

/**
 * ClassName:SetUserGroupLadel
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/3 21:38
 */
@Data
public class SetUserGroupLadle {

    @ApiModelProperty(value = "用户id",required = true)
    private Long userId;

    @ApiModelProperty(value = "组别",example = "2024级2组组长 ---> 2024$2",required = true)
    private String group;
}
