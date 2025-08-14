package weilai.team.officialWebSiteApi.entity.postComment.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.util.Base64CompressUtil;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * ClassName:WriteCommentDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/15 15:18
 */
@Data
@Slf4j
public class WritePostCommentDTO {

    @ApiModelProperty(value = "贴子id",required = true)
    @NotNull(message = "贴子id不能为空")
    private Long postId;

    @ApiModelProperty(value = "评论",required = true)
    @NotBlank(message = "评论不能为空")
    private String commentTxt;

    public void setCommentTxt(String commentTxt) {
        if(commentTxt.length() > 80000) {
            log.info("评论长度超过 80000，开始压缩，原大小: " + commentTxt.length());
            // 当图片质量大于 80000 时，需要压缩，将图片质量压缩为 80000 之内
            String[] split = commentTxt.split("<!-- IMG_SPLIT -->");
            float quality;
            if(split.length == 1) {
                // 长度为 1 表示只有文字
                this.commentTxt = commentTxt;
            } else if(split.length == 2) {
                // 长度为 2 表示只有图片
                try {
                    quality = Math.min(80000.0f / split[1].length(), 1.0f);
                    quality = Math.round(quality * 100) / 100.0f;
                    // 这里进行图片压缩，但是最大压缩为原来的 0.05，如果到达0.05f还是大于80000，那末直接用0.05压缩的图片
                    String compressImage = split[1];
                    while(compressImage.length() > 80000 && quality >= 0.05f) {
                        compressImage = Base64CompressUtil.compressImage(split[1], quality);
                        quality -= 0.01f;
                    }
                    this.commentTxt = "<!-- IMG_SPLIT -->" + compressImage + "<!-- IMG_SPLIT -->";
                } catch (IOException e) {
                    log.error("图片压缩失败，使用原画质");
                    this.commentTxt = commentTxt;
                }
            } else {
                // 长度为 3 表示有文字 + 图片
                try {
                    quality = Math.min(80000.0f / split[1].length(), 1.0f);
                    quality = Math.round(quality * 100) / 100.0f;
                    // 这里进行图片压缩，但是最大压缩为原来的 0.05，如果到达0.05f还是大于80000，那末直接用0.05压缩的图片
                    String compressImage = split[1];
                    while(compressImage.length() > 80000 && quality > 0.05f) {
                        compressImage = Base64CompressUtil.compressImage(split[1], quality);
                        quality -= 0.01f;
                    }
                    String text  = split[2];
                    this.commentTxt = "<!-- IMG_SPLIT -->" + compressImage + "<!-- IMG_SPLIT -->" + text;
                } catch (IOException e) {
                    log.error("图片压缩失败，使用原画质");
                    this.commentTxt = commentTxt;
                }
            }
        } else {
            this.commentTxt = commentTxt;
        }
        log.info("评论大小: {}", this.commentTxt.length());
    }
}
