package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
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
@AllArgsConstructor
public class UserInfoVO {
    /**
     * 学号[账号]
     */
    private String username;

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
     * 生活照(文本为json格式的集合)
     */
    private List<String> lifePhoto;

    /**
     * 最后登录时间,格式为YYYY-MM-DD HH:MM:SS
     */
    private Date lastLoginTime;
}
