package weilai.team.officialWebSiteApi.service.admin.impl;

import com.alibaba.fastjson2.JSON;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserInfoVO;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.util.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * ClassName:UserServiceImpl
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 11:45
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    UserUtil userUtil;
    @Override
    public ResponseResult<?> getUserInfo(HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        if(userInfo == null){
            return ResponseResult.Unauthorized;
        }
        UserInfoVO userInfoVO = new UserInfoVO(
                userInfo.getUsername(),
                userInfo.getEmail(),
                userInfo.getName(),
                userInfo.getSex(),
                userInfo.getClazz(),
                userInfo.getGrade(),
                userInfo.getGroup(),
                userInfo.getDirection(),
                userInfo.getStudyId(),
                userInfo.getHeadPortrait(),
                userInfo.getPhone(),
                userInfo.getQq(),
                userInfo.getGraduationDestination(),
                JSON.parseArray(userInfo.getLifePhoto(), String.class),
                userInfo.getLastLoginTime()
        );
        return ResponseResult.OK.put(userInfoVO);
    }
}
