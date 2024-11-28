package weilai.team.officialWebSiteApi.mapper.recruit;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;

/**
 * @author lzw
 * @date 2024/11/12 16:33
 * @description 作用：招新管理和报名的mapper
 */
@Mapper
public interface RecruitMapper extends BaseMapper<RecruitUser> {

}
