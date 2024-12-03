package weilai.team.officialWebSiteApi.entity.postComment.VO;


import lombok.Data;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * ClassName:CommentAllVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/16 17:15
 */
@Data
public class CommentAllVO{

    private Long commentId;

    private Long userId;

    private Long pointUser;

    private String commentTxt;

    private Date commentTime;

    private List<String> urls;

    private Long likeCount;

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
