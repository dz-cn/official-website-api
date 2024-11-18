package weilai.team.officialWebSiteApi.entity.postComment.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * ClassName:ReplyCommentDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 16:08
 */
@Data
public class ReplyCommentDTO {
    @ApiModelProperty(value = "一级评论id",required = true)
    private Long commentId;

    @ApiModelProperty(value = "@用户id",required = true)
    private Long userId;

    @ApiModelProperty("回复评论内容")
    private String commentTxt;

    @ApiModelProperty("回复图片,最多3张")
    private List<MultipartFile> photoUrls;
}
