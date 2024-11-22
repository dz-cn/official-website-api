package weilai.team.officialWebSiteApi.service.admin.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserCourseVO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserInfoVO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserPostInfoVO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserPostVO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserCourseMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Resource
    private FileService fileService;

    @Override
    public ResponseResult<?> getUserInfoByUserId(Long userId) {
        User user = userMapper.selectById(userId);
        UserInfoVO userInfoVO = new UserInfoVO(user);
        return ResponseResult.OK.put(userInfoVO);
    }

    @Override
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request) {
        User user = userUtil.getUserInfo(request);
        //判断并更新其他信息
        if (!MyString.isNull(updateUserInfoDTO.getName()) && updateUserInfoDTO.getName().length() <= 18) user.setName(updateUserInfoDTO.getName());
        if (!MyString.isNull(updateUserInfoDTO.getEmail()) && updateUserInfoDTO.getEmail().length() <= 25) user.setEmail(updateUserInfoDTO.getEmail());
        if (!MyString.isNull(updateUserInfoDTO.getSex()) && updateUserInfoDTO.getSex().length() <= 2) user.setSex(updateUserInfoDTO.getSex());
        if (!MyString.isNull(updateUserInfoDTO.getClazz()) && updateUserInfoDTO.getClazz().length() <= 15) user.setClazz(updateUserInfoDTO.getClazz());
        if (!MyString.isNull(updateUserInfoDTO.getGrade()) && updateUserInfoDTO.getGrade().length() <= 5) user.setGrade(updateUserInfoDTO.getGrade());
        if (!MyString.isNull(updateUserInfoDTO.getGroup()) && updateUserInfoDTO.getGroup().length() <= 5) user.setGroup(updateUserInfoDTO.getGroup());
        if (!MyString.isNull(updateUserInfoDTO.getDirection()) && updateUserInfoDTO.getDirection().length() <= 10) user.setDirection(updateUserInfoDTO.getDirection());
        if (!MyString.isNull(updateUserInfoDTO.getPhone()) && updateUserInfoDTO.getPhone().length() <= 11) user.setPhone(updateUserInfoDTO.getPhone());
        if (!MyString.isNull(updateUserInfoDTO.getQq()) && updateUserInfoDTO.getQq().length() <= 15) user.setQq(updateUserInfoDTO.getQq());
        if (!MyString.isNull(updateUserInfoDTO.getGraduationDestination()) && updateUserInfoDTO.getGraduationDestination().length() <= 20) user.setGraduationDestination(updateUserInfoDTO.getGraduationDestination());
        if (!MyString.isNull(updateUserInfoDTO.getUserDestination()) && updateUserInfoDTO.getUserDestination().length() <= 50) user.setUserDestination(updateUserInfoDTO.getUserDestination());

        //更新头像
        if (updateUserInfoDTO.getHeadPortrait() != null && FileUtil.isExpectedFileType(updateUserInfoDTO.getHeadPortrait(), FileTypeEnum.IMAGE)) {
            String headPortraitPath = fileService.uploadFile(updateUserInfoDTO.getHeadPortrait(), FileDirEnum.USER);
            if(headPortraitPath == null){
                return ResponseResult.SERVICE_ERROR;
            }
            user.setHeadPortrait(headPortraitPath);
        }

        //更新生活照片
        if (updateUserInfoDTO.getLifePhoto() != null) {
            List<MultipartFile> lifePhoto = updateUserInfoDTO.getLifePhoto();
            List<String> ls = new ArrayList<>();
            for(MultipartFile l : lifePhoto){
                String s = fileService.uploadFile(l, FileDirEnum.USER);
                if(s == null) return ResponseResult.SERVICE_ERROR;
                ls.add(s);
            }
            user.setLifePhoto(JSON.toJSONString(ls));
        }

        //更新数据库
        int i = userMapper.updateById(user);
        if(i <= 0){
            return ResponseResult.Bad_Request;
        }

        //更新redis
        redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(),user,Values.OUT_TIME);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> getUserCourse(Long userId) {
        UserCourse userCourse = userCourseMapper.selectAllByUseId(userId);
        if(userCourse == null){
            return ResponseResult.USER_NOT_FOUND_COURSE;
        }
        UserCourseVO userCourseVO = new UserCourseVO(userCourse);
        return ResponseResult.OK.put(userCourseVO);
    }

    @Override
    public ResponseResult<?> getUserPost(Long userId, Integer pageNum, Integer pageSize) {
        Page<UserPostVO> pageInfo = new Page<>(pageNum,pageSize);
        //查询用户的贴子
        List<UserPostVO> userPost = userMapper.getPostByUserId(pageInfo,userId);
        //查询所有贴子的点赞量，所有贴子的数量，我的贴子被收藏的数量，所有的贴子的评论数量
        UserPostInfoVO userPostAllInfo = userMapper.getUserPostAllInfo(userId);

        if(userPost.isEmpty()) return ResponseResult.USER_NOT_FOUND_POST;

        //封装数据
        Map<String,Object> map = new HashMap<>();
        map.put("userPost",userPost);
        map.put("userPostAllInfo",userPostAllInfo);
        map.put("pageInfo",pageInfo);
        return ResponseResult.OK.put(map);
    }

    @Override
    public ResponseResult<?> getUserCollect(Long userId, Integer pageNumber, Integer pageSize) {
        Page<UserPostVO> pageInfo = new Page<>(pageNumber,pageSize);
        List<UserPostVO> userCollect = userMapper.geUserCollect(pageInfo, userId);
        if(userCollect.isEmpty()) return ResponseResult.USER_NOT_FOUND_COLLECT;
        Map<String,Object> map = new HashMap<>();
        map.put("pageInfo",pageInfo);
        map.put("userCollect",userCollect);
        return ResponseResult.OK.put(map);
    }
}
