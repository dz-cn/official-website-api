package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author lzw
 * @date 2024/11/15 8:36
 * @description 作用： 管理面试报名人员的查询接口
 */
@ApiModel("查询的参数接口")
@Data
public class RecruitQueryDTO {

    /*
     * 报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰
     */
    @ApiModelProperty("报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰")
    private Integer interviewStatus;

    /*
     * 姓名
     */
    @ApiModelProperty("搜索的条件(姓名，qq号，邮箱，学号)")
    private String condition;


    /*
     * 年级
     */
    @ApiModelProperty("年级")
    private String grade;

    /*
     * 性别
     */
    @ApiModelProperty("性别")
    private String sex;

    /*
     * 班级
     */
    @ApiModelProperty("班级")
    private String clazz;

    /*
     * 报名时间
     */
    @ApiModelProperty("报名时间(格式2023-02-21 - 2023-02-24)")
    private String dateString;

    /*
     * 页数
     */
    @ApiModelProperty("每页的数量，默认10条")
    private Long pageNum = 1L;

    /*
     * 每页数量
     */
    @ApiModelProperty("当前的页码，默认第一页")
    private Long pageSize = 10L;


    public void setPageNum(Long pageNum) {
        if (pageNum != null) {
            this.pageNum = pageNum;
        } else {
            this.pageNum = 1L;
        }
    }

    public void setPageSize(Long pageSize) {
        if (pageSize != null) {
            this.pageSize = pageSize;
        } else {
            this.pageSize = 10L;
        }
    }

}
