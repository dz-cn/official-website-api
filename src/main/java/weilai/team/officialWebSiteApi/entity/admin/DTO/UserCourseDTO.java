package weilai.team.officialWebSiteApi.entity.admin.DTO;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ClassName:UserCourseDTO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/23 7:53
 */
@Data
public class UserCourseDTO {

    /**
     * 星期
     */
    @ApiModelProperty(value = "星期[1,2,3,4,5,6,7]",required = true)
    private Integer weekTime;

    /**
     * 课程名称
     */
    @ApiModelProperty(value = "课程名称",required = true)
    private String courseName;

    /**
     * 课程周数
     */
    @ApiModelProperty(value = "课程周数",required = true)
    private String weeks;

    /**
     * 上课时间
     */
    @ApiModelProperty(value = "上课时间",required = true)
    private String courseTime;

    /**
     * 课程地点
     */
    @ApiModelProperty(value = "课程地点",required = true)
    private String coursePlace;

    /**
     * 课程id
     */
    @ApiModelProperty(value = "课程id[仅当修改时使用]")
    private Long oneCourseId;
}
