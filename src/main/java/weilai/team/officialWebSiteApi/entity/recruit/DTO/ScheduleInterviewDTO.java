package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author lzw
 * @date 2024/11/25 11:05
 * @description 作用： 安面试官的参数
 */
@ApiModel("安排面试官的参数")
@Data
public class ScheduleInterviewDTO {

    @ApiModelProperty("面试记录的id")
    @NotNull
    private Long id;
    @ApiModelProperty("面试官1的id")
    private Long firstHr;
    @ApiModelProperty("面试官2的id")
    private Long secondHr;
    @ApiModelProperty("面试官3的id")
    private Long thirdHr;
    @ApiModelProperty("面试的时间(字符串)")
    private String interviewTime;
    @ApiModelProperty("面试的地点")
    private String place;
    @ApiModelProperty("面试轮次，1:一面;2:二面")
    private Integer round;
}
