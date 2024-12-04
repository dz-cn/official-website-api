package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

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

    @ApiModelProperty("面试的轮次(2代表一面、4代表二面)")
    private Integer round;

    @ApiModelProperty(value = "面试的状态（默认是查询全部，-2代表全部、-1代表待我面试、3代表已录取、5代表未录取、6代表待反馈）",required = true)
    @NotNull
    private Integer interviewStatus;

    @ApiModelProperty("分页的参数")
    @NotNull
    private PageDTO pageDTO;

}
