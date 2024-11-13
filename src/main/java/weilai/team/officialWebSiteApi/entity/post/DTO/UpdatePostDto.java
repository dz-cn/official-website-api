package weilai.team.officialWebSiteApi.entity.post.DTO;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改的贴子内容
 * @TableName post
 */
@Data
public class UpdatePostDto implements Serializable {
    /**
     * 帖子id
     */
    private Long id;

    /**
     * 贴子标题(字符 <= 30)
     */
    private String title;

    /**
     * 贴子文本内容(文本 <= 65535)
     */
    private String postTxt;

    /**
     * 贴子摘要(字符 <= 100)
     */
    private String postAbstract;

    /**
     * 类型(1博客|2公告|3交流 |4头脑风暴)
     */
    private Integer type;

    @TableField(exist = false)
    private static final long serialVersionUID = 15645625L;
}