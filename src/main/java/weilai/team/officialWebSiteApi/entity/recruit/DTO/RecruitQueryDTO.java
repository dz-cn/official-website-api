package weilai.team.officialWebSiteApi.entity.recruit.DTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author lzw
 * @date 2024/11/15 8:36
 * @description 作用： 管理面试报名人员的查询接口
 */
@ApiModel("查询的参数接口")
public class RecruitQueryDTO {

    /*
      * 报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰
     */
    @ApiModelProperty("报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰")
    private Integer status;

    /*
      * 姓名
     */
    @ApiModelProperty("姓名")
    private String name;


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
    @ApiModelProperty("报名时间")
    private Date createTime;

    /*
      * 页数
     */
    @ApiModelProperty("每页的数量，默认10条")
    private Integer pageNum;

    /*
      * 每页数量
     */
    @ApiModelProperty("当前的页码，默认第一页")
    private Integer pageSize;
}
