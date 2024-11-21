package weilai.team.officialWebSiteApi.service.recruit.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.Query;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.recruit.DO.RecruitUser;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitQueryDTO;
import weilai.team.officialWebSiteApi.mapper.recruit.RecruitMapper;
import weilai.team.officialWebSiteApi.service.recruit.RecruitManageService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;

/**
 * @author lzw
 * @date 2024/11/11 15:07
 * @description 作用：招新的管理相关业务实现
 */
@Service
public class RecruitManageServiceImpl implements RecruitManageService {


    @Resource
    private RecruitMapper recruitMapper;

    @Override
    public ResponseResult<?> listAllRecruitUser(RecruitQueryDTO recruitQueryDTO) {
        //
        LambdaQueryWrapper<RecruitUser> queryWrapper = new QueryWrapper<RecruitUser>().lambda()
                .eq(RecruitUser::getIsDeleted,0);





        return null;
    }
}
