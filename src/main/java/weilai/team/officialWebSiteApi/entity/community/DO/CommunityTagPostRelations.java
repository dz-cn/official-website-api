package weilai.team.officialWebSiteApi.entity.community.DO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @TableName community_tag_post_relations
 */
@TableName(value ="community_tag_post_relations")
@Data
public class CommunityTagPostRelations implements Serializable {
    @TableId
    private Long relationId;

    private Integer tagId;

    private Integer postId;

    private static final long serialVersionUID = 1L;
}