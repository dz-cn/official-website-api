package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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

    @ApiModelProperty("用户的id")
    private Long userId;
    @ApiModelProperty("面试官1的id")
    private Long firstHr;
    @ApiModelProperty("面试官2的id")
    private Long secondHr;
    @ApiModelProperty("面试官3的id")
    private Long thirdHr;
    @ApiModelProperty("面试的时间")
    private String interviewTime;
    @ApiModelProperty("面试的地点")
    private String place;
    @ApiModelProperty("2待面试3面试通过4待二面5淘汰6待反馈，和recruit_user表中的状态同步")
    private Integer interviewStatus;
}
