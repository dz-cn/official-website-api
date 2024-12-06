package weilai.team.officialWebSiteApi.entity.admin.VO;

import com.alibaba.fastjson2.JSON;
import lombok.Data;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UserCourseBO;

import java.util.ArrayList;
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
            allCourse = new ArrayList<>();
            allCourse.add(JSON.parseArray(userCourse.getMonday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getTuesday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getWednesday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getThursday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getFriday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getSaturday(),UserCourseBO.class));
            allCourse.add(JSON.parseArray(userCourse.getSunday(),UserCourseBO.class));
        }
    }

    /**
     * 课程id
     */
    private Long courseId;

    private List<List<UserCourseBO>> allCourse;
}
