package weilai.team.officialWebSiteApi.entity.recruit.DO;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
/**
* 面试评价表
* @TableName recruit_interview
*/
@Data
@TableName("recruit_interview")
public class RecruitInterview implements Serializable {

    /**
    * ID，主键自增
    */
    @NotNull(message="[ID，主键自增]不能为空")
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("ID，主键自增")
    private Long id;
    /**
    * 面试人的ID，与面试人表关联
    */
    @NotNull(message="[面试人的ID，与面试人表关联]不能为空")
    @ApiModelProperty("面试人的ID，与面试人表关联")
    private Long userId;
    /**
    * 面试官1,和面试官的id关联
    */
    @NotNull(message="[面试官1,和面试官的id关联]不能为空")
    @ApiModelProperty("面试官1,和面试官的id关联")
    private Long firstHr;
    /**
    * 面试官2，和面试官的id关联
    */
    @NotNull(message="[面试官2，和面试官的id关联]不能为空")
    @ApiModelProperty("面试官2，和面试官的id关联")
    private Long secondHr;
    /**
    * 面试官3，和面试官的id关联
    */
    @NotNull(message="[面试官3，和面试官的id关联]不能为空")
    @ApiModelProperty("面试官3，和面试官的id关联")
    private Long thirdHr;
    /**
    * 面试的时间
    */
    @ApiModelProperty("面试的时间")
    private String interviewTime;
    /**
    * 面试的地点
    */
    @Size(max= 30,message="编码长度不能超过30")
    @ApiModelProperty("面试的地点")
    @Length(max= 30,message="编码长度不能超过30")
    private String place;
    /**
    * 面试的级别，1代表一面，2代表二面
    */
    @ApiModelProperty("面试的状态（2待面试3面试通过4待二面5淘汰6待反馈，和recruit_user表中的状态同步）")
    private Integer interviewStatus;
    /**
    * 500字以内的面评
    */
    @Size(max= 500,message="编码长度不能超过500")
    @ApiModelProperty("500字以内的面评")
    @Length(max= 500,message="编码长度不能超过500")
    private String firstComment;


    @Size(max= 500,message="编码长度不能超过500")
    @ApiModelProperty("500字以内的面评")
    @Length(max= 500,message="编码长度不能超过500")
    private String secondComment;
}
