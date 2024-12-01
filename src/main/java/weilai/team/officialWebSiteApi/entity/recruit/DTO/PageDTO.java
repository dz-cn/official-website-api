package weilai.team.officialWebSiteApi.entity.recruit.DTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lzw
 * @date 2024/11/30 20:24
 * @description 作用：
 */
@Data
public class PageDTO {

    @ApiModelProperty("页码（默认是1）")
    private Integer pageNo = 1;

    @ApiModelProperty("每页数量（默认是10）")
    private Integer pageSize = 10;

    public void setPageNo(Integer pageNo) {
        if (pageNo != null){
            this.pageNo = pageNo;
            return;
        }
        this.pageNo = 1;
    }

    public void setPageSize(Integer pageSize) {
        if (pageSize != null){
            this.pageSize = pageSize;
            return;
        }
        this.pageSize = 1;
    }
}
