package weilai.team.officialWebSiteApi.entity.post.VO;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 前端接收的贴子内容
 * @TableName post
 */
@Data
public class PostVo implements Serializable {
    /**
     * 发帖用户id
     */
    private Long userId;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 访问量
     */
    private Integer viewCount;

    /**
     * 发布时间,格式为YYYY-MM-DD HH:MM:SS
     */
    private LocalDateTime postTime;

    /**
     * 贴子标题(字符 <= 30)
     */
    private String title;

    /**
     * 贴子文本内容(文本 <= 65535)
     */
    private String postTxt;

    @TableField(exist = false)
    private static final long serialVersionUID = 15645625L;
}