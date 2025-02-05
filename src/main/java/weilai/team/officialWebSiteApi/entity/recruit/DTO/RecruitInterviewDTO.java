package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lzw
 * @date 2024/12/3 17:20
 * @description 作用： 面试页面的 查询参数
 */
@Data
@ApiModel("面试页面的 查询参数")
public class RecruitInterviewDTO {

    @ApiModelProperty("按照姓名查询")
    private String name;

    @ApiModelProperty("按照年级查询")
    private String grade;

    @ApiModelProperty("面试的轮次(默认是1全部，1代表一面、2代表二面)")
    private Integer round;

    @ApiModelProperty(value = "面试的状态（-1查询全部，0查询待我面试，1待反馈；2已录取；3未录取）",required = true)
    @NotNull
    private Integer status;

    @ApiModelProperty("面试时间")
    private String date;

    @ApiModelProperty("面试官的id（可以多个）")
    private List<Integer> ids;

    @ApiModelProperty("分页的参数，不传查所有")
    private PageDTO pageDTO;

}
