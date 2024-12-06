package weilai.team.officialWebSiteApi.mapper.recruit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitInterview;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;

/**
 * @author lzw
 * @date 2024/11/25 11:14
 * @description 作用： 招新面试的mapper
 */
public interface RecruitInterviewMapper extends BaseMapper<RecruitInterview> {

    /**
     * 插入面试人员
     * @param userId 用户id
     * @param name 用户姓名
     */
    void insertInterviewUser(@Param("userId") Long userId, @Param("name") String name, @Param("grade") String grade);
}
