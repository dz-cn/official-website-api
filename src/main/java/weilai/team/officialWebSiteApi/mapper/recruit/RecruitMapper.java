package weilai.team.officialWebSiteApi.mapper.recruit;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitInterview;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.VO.HrVO;
import weilai.team.officialWebSiteApi.entity.recruit.VO.RecruitInterviewVO;

import java.util.List;

/**
 * @author lzw
 * @date 2024/11/12 16:33
 * @description 作用：招新管理和报名的mapper
 */
@Mapper
public interface RecruitMapper extends BaseMapper<RecruitUser> {

    /**
     * 查询面试页面的信息
     * @param recruitInterviewPage  分页对象
     * @param wrapper 查询的Wrapper
     */
    IPage<RecruitInterviewVO> selectMyPage(Page<RecruitUser> recruitInterviewPage, @Param("ew") LambdaQueryWrapper<RecruitInterview> wrapper);


    /**
     * 根据ids查询用户的id和姓名
     * @param queryWrapper 查询条件
     * @return 返回结果
     */
    List<RecruitInterview> selectIdAndNameList(@Param("ew")LambdaQueryWrapper<RecruitUser> queryWrapper);


    /**
     * 根据id获取面试官的信息
     * @param id 面试官的id
     * @return 返回信息
     */
    @Select("select id,name,head_portrait from user where id = #{id}")
    HrVO getHrById(@Param("id") Integer id);

}
