package weilai.team.officialWebSiteApi.entity.post.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageResult<T> {

    @ApiModelProperty(value = "帖子总条数")
    private Long total;

    @ApiModelProperty(value = "该页的帖子列表")
    private T data;
}
