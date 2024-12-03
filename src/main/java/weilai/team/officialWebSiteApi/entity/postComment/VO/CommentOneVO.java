package weilai.team.officialWebSiteApi.entity.postComment.VO;

import lombok.Data;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * ClassName:CommentOne
 * Description:
 * 内部数据转换层
 * @Author:独酌
 * @Create:2024/11/16 11:26
 */
@Data
public class CommentOneVO {

    private Long commentId;

    private Long userId;

    private String commentTxt;

    private Date commentTime;

    private List<String> urls;

    private Long likeCount;

    private Integer commentCount;

    private Boolean isLike;

    private Integer isMyComment;

    /*
    重写set方法，适应数据库中存储的格式
     */
    public void setUrls(String urls) {
        if(urls != null)
            // 分割负，一般文件名不会有这些特殊符号
            this.urls = Arrays.asList(urls.split(","));
        else this.urls = null;
    }
}
