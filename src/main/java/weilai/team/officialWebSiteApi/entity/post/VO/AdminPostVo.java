package weilai.team.officialWebSiteApi.entity.post.VO;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
@Data
public class AdminPostVo implements Serializable {
    @ApiModelProperty("贴子标题(字符 <= 30)")
    private String title;

    @ApiModelProperty("发帖用户名")
    private String name;

    @ApiModelProperty("发布时间,格式为YYYY-MM-DD HH:MM:SS")
    private LocalDateTime postTime;

    @ApiModelProperty("类型(1博客|2公告|3交流 |4头脑风暴)")
    private String type;

    @TableField(exist = false)
    private static final long serialVersionUID = 15645625L;
}
