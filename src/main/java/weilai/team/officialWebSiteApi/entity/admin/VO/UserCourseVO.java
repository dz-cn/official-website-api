package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.Data;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;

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
            monday = userCourse.getMonday();
            tuesday = userCourse.getTuesday();
            wednesday = userCourse.getWednesday();
            thursday = userCourse.getThursday();
            friday = userCourse.getFriday();
            saturday = userCourse.getSaturday();
            sunday = userCourse.getSunday();
        }
    }

    /**
     * 课程id
     */
    private Long courseId;

    /**
     * 星期一的课表（<=300）
     */
    private String monday;

    /**
     * 星期二的课表（<=300）
     */
    private String tuesday;

    /**
     * 星期三的课表（<=300）
     */
    private String wednesday;

    /**
     * 星期四的课表（<=300）
     */
    private String thursday;

    /**
     * 星期五的课表（<=300）
     */
    private String friday;

    /**
     * 星期六的课表（<=300）
     */
    private String saturday;

    /**
     * 星期日的课表（<=300）
     */
    private String sunday;
}
