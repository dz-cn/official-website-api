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

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "QQ号")
    private String qq;

    @ApiModelProperty(value = "毕业去向")
    private String graduationDestination;

    @ApiModelProperty(value = "个性签名")
    private String userDestination;
}
