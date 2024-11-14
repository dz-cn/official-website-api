package weilai.team.officialWebSiteApi.service.admin.impl;

import com.alibaba.fastjson2.JSON;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserInfoVO;
import weilai.team.officialWebSiteApi.mapper.admin.UserCourseMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.util.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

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
    private UserUtil userUtil;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserCourseMapper userCourseMapper;

    @Override
    public ResponseResult<?> getUserInfo(HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        if(userInfo == null){
            return ResponseResult.Unauthorized;
        }
        UserCourse userCourse = userCourseMapper.selectById(userInfo.getId());
        UserInfoVO userInfoVO = new UserInfoVO(userInfo,userCourse);
        return ResponseResult.OK.put(userInfoVO);
    }

    @Override
    public ResponseResult<?> getUserInfoByUserId(Long userId) {
        User user = userMapper.selectById(userId);
        if(user == null){
            return ResponseResult.NOT_FOUND;
        }
        UserCourse userCourse = userCourseMapper.selectById(userId);
        UserInfoVO userInfoVO = new UserInfoVO(user,userCourse);
        return ResponseResult.OK.put(userInfoVO);
    }

    @Override
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request) {
        User user = userUtil.getUserInfo(request);
        if (updateUserInfoDTO.getName()!= null && updateUserInfoDTO.getName().length() > 18) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getEmail()!= null && updateUserInfoDTO.getEmail().length() > 25) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getSex()!= null && updateUserInfoDTO.getSex().length() > 2) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getClazz()!= null && updateUserInfoDTO.getClazz().length() > 15) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getGrade()!= null && updateUserInfoDTO.getGrade().length() > 5) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getGroup()!= null && updateUserInfoDTO.getGroup().length() > 5) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getDirection()!= null && updateUserInfoDTO.getDirection().length() > 10) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getHeadPortrait()!= null && updateUserInfoDTO.getHeadPortrait().length() > 150) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getPhone()!= null && updateUserInfoDTO.getPhone().length() > 11) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getQq()!= null && updateUserInfoDTO.getQq().length() > 15) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getGraduationDestination()!= null && updateUserInfoDTO.getGraduationDestination().length() > 50) {
            return ResponseResult.Bad_Request;
        }
        if (updateUserInfoDTO.getLifePhoto()!= null && updateUserInfoDTO.getLifePhoto().length() > 1000) {
            return ResponseResult.Bad_Request;
        }
        user.setEmail(updateUserInfoDTO.getEmail());
        user.setName(updateUserInfoDTO.getName());
        user.setSex(updateUserInfoDTO.getSex());
        user.setClazz(updateUserInfoDTO.getClazz());
        user.setGrade(updateUserInfoDTO.getGrade());
        user.setGroup(updateUserInfoDTO.getGroup());
        user.setDirection(updateUserInfoDTO.getDirection());
        user.setHeadPortrait(updateUserInfoDTO.getHeadPortrait());
        user.setPhone(updateUserInfoDTO.getPhone());
        user.setQq(updateUserInfoDTO.getQq());
        user.setGraduationDestination(updateUserInfoDTO.getGraduationDestination());
        user.setLifePhoto(updateUserInfoDTO.getLifePhoto());
        //更新数据库
        int i = userMapper.updateById(user);
        if(i <= 0){
            return ResponseResult.Bad_Request;
        }
        //更新redis
        redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(),user,Values.OUT_TIME);
        return ResponseResult.OK;
    }
}
