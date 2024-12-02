package weilai.team.officialWebSiteApi.entity.recruit.VO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;
/**
 * @author lzw
 * @date 2024/11/21 16:36
 * @description 作用： 返回用户的信息
 */
@Data
public class RecruitUserVO {
    @ApiModelProperty("报名用户id，主键自增")
    private Long id;
    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    private String name;
    /**
     * 年级
     */
    @ApiModelProperty("年级")
    private String grade;
    /**
     * 班级
     */
    @ApiModelProperty("班级")
    private String clazz;
    /**
     * 学号
     */
    @ApiModelProperty("学号")
    private String studentId;
    /**
     * 性别
     */
    @ApiModelProperty("性别")
    private String sex;
    /**
     * QQ
     */
    @ApiModelProperty("QQ")
    private String qqNumber;
    /**
     * 邮箱
     */
    @ApiModelProperty("邮箱")
    private String email;
    /**
     * 报名要的word文件的地址
     */
    @ApiModelProperty("报名要的word文件的地址")
    private String fileUrl;

    /**
     * 报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰
     */
    @ApiModelProperty("报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰")
    private Integer interviewStatus;
}
