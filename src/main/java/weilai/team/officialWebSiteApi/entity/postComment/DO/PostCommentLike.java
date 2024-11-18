package weilai.team.officialWebSiteApi.entity.postComment.DO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 评论的点赞
 * @TableName post_comment_like
 */
@TableName(value ="post_comment_like")
@Data
public class PostCommentLike implements Serializable {
    /**
     * 主键自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评论id
     */
    private Long commentId;

    /**
     * 点赞用户id
     */
    private Long likeUser;

    @TableField(exist = false)
    private static final long serialVersionUID = 94389570937L;
}