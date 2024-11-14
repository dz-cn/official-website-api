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
 * @TableName community_tag
 */
@TableName(value ="community_tag")
@Data
public class CommunityTag implements Serializable {
    @TableId
    private Long tid;

    private String tagName;

    private Integer tagUses;

    private Integer isDeleted;

    private static final long serialVersionUID = 1L;
}