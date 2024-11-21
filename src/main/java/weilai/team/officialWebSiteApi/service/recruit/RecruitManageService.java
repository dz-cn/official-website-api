package weilai.team.officialWebSiteApi.service.recruit;
import weilai.team.officialWebSiteApi.entity.postComment.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.util.ResponseResult;
/**
 * @author lzw
 * @date 2024/11/11 15:07
 * @description 作用：招新的管理相关业务
 */
public interface RecruitManageService {

    /**
     * 获取所有报名用户
     * @param recruitQueryDTO 查询参数
     * @return 返回所有报名用户的分页数据
     */
    ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO);


}
