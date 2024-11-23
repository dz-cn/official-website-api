package weilai.team.officialWebSiteApi.entity.admin.VO;

import com.alibaba.fastjson2.JSON;
import lombok.Data;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;

import java.util.Date;
import java.util.List;

/**
 * ClassName:UserInfoVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 20:21
 */
@Data
public class UserInfoVO {

    public UserInfoVO(User user) {
        userId = user.getId();
        email = user.getEmail();
        name = user.getName();
        sex = user.getSex();
        clazz = user.getClazz();
        grade = user.getGrade();
        group = user.getGroup();
        direction = user.getDirection();
        studyId = user.getStudyId();
        headPortrait = user.getHeadPortrait();
        phone = user.getPhone();
        qq = user.getQq();
        graduationDestination = user.getGraduationDestination();
        userDestination = user.getUserDestination();
        lifePhoto = JSON.parseArray(user.getLifePhoto(), String.class);
        lastLoginTime = user.getLastLoginTime();
    }

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 姓名 <= 5
     */
    private String name;

    /**
     * 性别
     */
    private String sex;

    /**
     * 班级<= 10
     */
    private String clazz;

    /**
     * 年级 <= 5
     */
    private String grade;

    /**
     * 组别<= 5
     */
    private String group;

    /**
     * 方向<= 10
     */
    private String direction;

    /**
     * 学号<= 15
     */
    private String studyId;

    /**
     * 头像
     */
    private String headPortrait;

    /**
     * 手机号
     */
    private String phone;

    /**
     * qq号
     */
    private String qq;

    /**
     * 毕业去向
     */
    private String graduationDestination;

    /**
     * 个性签名
     */
    private String userDestination;

    /**
     * 生活照(文本为json格式的集合)
     */
    private List<String> lifePhoto;

    /**
     * 最后登录时间,格式为YYYY-MM-DD HH:MM:SS
     */
    private Date lastLoginTime;
}
