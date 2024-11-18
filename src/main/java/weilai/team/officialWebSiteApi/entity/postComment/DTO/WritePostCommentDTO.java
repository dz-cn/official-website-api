package weilai.team.officialWebSiteApi.entity.postComment.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ClassName:WriteCommentDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 15:18
 */
@Data
public class WritePostCommentDTO {

    @ApiModelProperty(value = "贴子id",required = true)
    @NotNull(message = "贴子id不能为空")
    private Long postId;

    @ApiModelProperty("评论")
    private String commentTxt;

    @ApiModelProperty("评论图片, 最多3张")
    private List<MultipartFile> photoUrls;
}
