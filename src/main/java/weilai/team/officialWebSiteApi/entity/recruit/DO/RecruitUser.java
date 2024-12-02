package weilai.team.officialWebSiteApi.entity.recruit.DO;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
* 报名的用户
* @TableName recruit_user
*/
@TableName("recruit_user")
@Data
public class RecruitUser implements Serializable {

    /**
    * 报名用户id，主键自增
    */
    @TableId(type = IdType.AUTO)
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
    * 投递简历的时间
    */
    @ApiModelProperty("投递简历的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH-mm-ss")
    private LocalDateTime createTime;
    /**
    * 上次状态修改的时间
    */
    @ApiModelProperty("上次状态修改的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH-mm-ss")
    private LocalDateTime updateTime;
    /**
    * 是否删除，0表示未删除，1表示已删除,加上@TableField("isDeleted")，否则mybatis-plus会将他识别为deleted
    */
    @TableField("is_deleted")
    @ApiModelProperty("是否删除，0表示未删除，1表示已删除")
    private Integer isDeleted;
    /**
    * 报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰
    */
    @ApiModelProperty("报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰")
    private Integer interviewStatus;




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
