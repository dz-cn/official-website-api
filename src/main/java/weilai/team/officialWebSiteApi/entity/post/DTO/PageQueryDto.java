package weilai.team.officialWebSiteApi.entity.post.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分页所需条件
 */
@Data
public class PageQueryDto {

    @ApiModelProperty(value = "每页的条数")
    private Integer pageSize;

    @ApiModelProperty(value = "页数")
    private Integer page;

    @ApiModelProperty(value = "帖子标题")
    private String title;

    @ApiModelProperty(value = "帖子的开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "帖子的结束时间")
    private LocalDateTime endTime;

    @ApiModelProperty("类型")
    private Integer type;
}
