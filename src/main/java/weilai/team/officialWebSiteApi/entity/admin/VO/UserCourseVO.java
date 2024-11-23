package weilai.team.officialWebSiteApi.entity.admin.VO;

import com.alibaba.fastjson2.JSON;
import lombok.Data;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UserCourseBO;

import java.util.List;

/**
 * ClassName:UserCourseVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/19 20:44
 */
@Data
public class UserCourseVO{

    public UserCourseVO(UserCourse userCourse){
        if(userCourse != null){
            courseId = userCourse.getId();
            monday = JSON.parseArray(userCourse.getMonday(),UserCourseBO.class);
            tuesday = JSON.parseArray(userCourse.getTuesday(),UserCourseBO.class);
            wednesday = JSON.parseArray(userCourse.getWednesday(),UserCourseBO.class);
            thursday = JSON.parseArray(userCourse.getThursday(),UserCourseBO.class);
            friday = JSON.parseArray(userCourse.getFriday(),UserCourseBO.class);
            saturday = JSON.parseArray(userCourse.getSaturday(),UserCourseBO.class);
            sunday = JSON.parseArray(userCourse.getSunday(),UserCourseBO.class);
        }
    }

    /**
     * 课程id
     */
    private Long courseId;

    /**
     * 星期一的课表（<=300）
     */
    private List<UserCourseBO> monday;

    /**
     * 星期二的课表（<=300）
     */
    private List<UserCourseBO> tuesday;

    /**
     * 星期三的课表（<=300）
     */
    private List<UserCourseBO> wednesday;

    /**
     * 星期四的课表（<=300）
     */
    private List<UserCourseBO> thursday;

    /**
     * 星期五的课表（<=300）
     */
    private List<UserCourseBO> friday;

    /**
     * 星期六的课表（<=300）
     */
    private List<UserCourseBO> saturday;

    /**
     * 星期日的课表（<=300）
     */
    private List<UserCourseBO> sunday;
}
