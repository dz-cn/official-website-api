package weilai.team.officialWebSiteApi.entity.post.DTO;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 分页所需条件
 */
@Data
public class PageQueryDto {

    @ApiModelProperty(value = "每页的条数",required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "页数",required = true)
    private Integer page;

    @ApiModelProperty(value = "类型",required = true)
    private Integer type;
}
