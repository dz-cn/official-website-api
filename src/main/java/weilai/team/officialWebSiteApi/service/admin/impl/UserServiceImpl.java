package weilai.team.officialWebSiteApi.service.admin.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import org.springframework.core.io.InputStreamSource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import weilai.team.officialWebSiteApi.config.MinioConfigProperties;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateUserInfoDTO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UserCourseBO;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UserCourseDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.*;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserCourseMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagMapper;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagPostRelationsMapper;
import weilai.team.officialWebSiteApi.service.admin.UserService;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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
    private RedisCacheUtil redisCacheUtil;

    @Resource
    private MinioUtil minioUtil;

    @Resource
    private MinioConfigProperties minioConfigProperties;

    @Resource
    private CommunityTagMapper communityTagMapper;

    @Resource
    private CommunityTagPostRelationsMapper communityTagPostRelationsMapper;

    @Override
    public ResponseResult<?> getUserInfoByUserId(Long userId) {
        //利用Redis进行缓存
        User user = redisCacheUtil.queryWithPassThroughByString(
                Values.USER_INFO_PREFIX,
                userId,
                User.class,()-> userMapper.selectById(userId),
                Values.USER_INFO_OUT_TIME,
                TimeUnit.HOURS
        );
        if(user == null)
            return ResponseResult.USER_NOT_FOUND;
        return ResponseResult.OK.put(new UserInfoVO(user));
    }

    @Override
    public ResponseResult<?> updateUserInfo(UpdateUserInfoDTO updateUserInfoDTO, HttpServletRequest request) {
        User user = userUtil.getUserInfo(request);
        //判断并更新其他信息
        if (!MyString.isNull(updateUserInfoDTO.getPhone()) && updateUserInfoDTO.getPhone().length() <= 11) user.setPhone(updateUserInfoDTO.getPhone());
        if (!MyString.isNull(updateUserInfoDTO.getQq()) && updateUserInfoDTO.getQq().length() <= 15) user.setQq(updateUserInfoDTO.getQq());
        if (!MyString.isNull(updateUserInfoDTO.getGraduationDestination()) && updateUserInfoDTO.getGraduationDestination().length() <= 20) user.setGraduationDestination(updateUserInfoDTO.getGraduationDestination());
        if (!MyString.isNull(updateUserInfoDTO.getUserDestination()) && updateUserInfoDTO.getUserDestination().length() <= 50) user.setUserDestination(updateUserInfoDTO.getUserDestination());
        if(updateUserInfoDTO.getLanQiaoCount() != null) user.setLanQiaoCount(updateUserInfoDTO.getLanQiaoCount());
        if(updateUserInfoDTO.getCopyrightCount() != null) user.setCopyrightCount(updateUserInfoDTO.getCopyrightCount());
        if(updateUserInfoDTO.getSalaryYear() != null) user.setSalaryYear(updateUserInfoDTO.getSalaryYear());
        if(!MyString.isNull(updateUserInfoDTO.getArea())) user.setArea(updateUserInfoDTO.getArea());

        //更新数据库
        int i = userMapper.updateById(user);
        if (i <= 0) {
            return ResponseResult.Bad_Request;
        }

        //更新redis
        redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(), user, Values.OUT_TIME);

        //删除Redis缓存
        redisCacheUtil.deleteRedis(Values.USER_INFO_PREFIX + user.getId());

        return ResponseResult.OK;
    }

    /**
     * 获取用户的生活照片
     * @param userId 用户id
     * @return 用户生活照片
     */
    @Override
    public ResponseResult<?> getUserLifePhotoByUserId(Long userId) {
        List<String> leftPhoto = redisCacheUtil.queryWithPassThroughToList(
                Values.USER_LEFT_PHOTO,
                userId,
                String.class,
                () -> {
                    UserLifePhoto r = userMapper.selectLifePhotoById(userId);
                    return r == null ? null : r.getLifePhoto();
                },
                Values.USER_LEFT_PHOTO_OUT_TIME,
                TimeUnit.HOURS
        );
        return ResponseResult.OK.put(leftPhoto);
    }

    @Override
    public ResponseResult<?> updateUserHeadPortrait(MultipartFile headPortrait, HttpServletRequest request) {
        User user = userUtil.getUserInfo(request);
        String originalFilename = user.getHeadPortrait();
        //更新头像
        if (headPortrait != null && FileUtil.isExpectedFileType(headPortrait, FileTypeEnum.IMAGE)) {
            String headPortraitPath = minioUtil.uploadImage(headPortrait, minioConfigProperties.getBucketName());
            if (headPortraitPath == null) {
                return ResponseResult.Bad_Request;
            }
            user.setHeadPortrait(headPortraitPath);
            //更新数据库
            int i = userMapper.updateById(user);
            if (i <= 0) {
                return ResponseResult.Bad_Request;
            }

            // 删除原文件
            minioUtil.deleteFile(originalFilename);

            //更新redis
            redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(), user, Values.OUT_TIME);

            //删除Redis缓存
            redisCacheUtil.deleteRedis(Values.USER_INFO_PREFIX + user.getId());

            return ResponseResult.OK;
        } else {
            return ResponseResult.Bad_Request;
        }

    }

    @Override
    public ResponseResult<?> addUserLifePhoto(List<MultipartFile> lifePhoto, HttpServletRequest request) {
        User user = userUtil.getUserInfo(request);
        List<String> ls = JSON.parseArray(user.getLifePhoto(), String.class);
        if(ls == null) ls = new ArrayList<>();
        //更新生活照片
        if (lifePhoto != null && !lifePhoto.isEmpty()) {
            for (MultipartFile l : lifePhoto) {
                String s = minioUtil.uploadImage(l, minioConfigProperties.getBucketName());
                if (s == null) return ResponseResult.SERVICE_ERROR;
                ls.add(s);
            }
            user.setLifePhoto(JSON.toJSONString(ls));
        } else {
            return ResponseResult.Bad_Request.put(lifePhoto);
        }

        //更新数据库
        int i = userMapper.updateById(user);
        if (i <= 0) {
            return ResponseResult.Bad_Request;
        }

        //更新redis
        redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(), user, Values.OUT_TIME);

        //删除Redis缓存
        redisCacheUtil.deleteRedis(Values.USER_INFO_PREFIX + user.getId());
        redisCacheUtil.deleteRedis(Values.USER_LEFT_PHOTO + user.getId());

        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteUserLifePhoto(String url, HttpServletRequest request) {
        if(url == null || url.isEmpty()) {
            return ResponseResult.Bad_Request.put("接收到的url：" + url);
        }
        User user = userUtil.getUserInfo(request);
        List<String> ls = JSON.parseArray(user.getLifePhoto(), String.class);
        if(ls != null)
            ls.remove(url);

        user.setLifePhoto(JSON.toJSONString(ls));
        //更新数据库
        int i = userMapper.updateById(user);
        if (i <= 0) {
            return ResponseResult.Bad_Request;
        }

        //删除文件
        minioUtil.deleteFile(url);

        //更新redis
        redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + user.getUsername(), user, Values.OUT_TIME);

        //删除Redis缓存
        redisCacheUtil.deleteRedis(Values.USER_INFO_PREFIX + user.getId());
        redisCacheUtil.deleteRedis(Values.USER_LEFT_PHOTO + user.getId());

        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> getUserCourse(Long userId) {
        //利用Redis进行缓存
        UserCourseVO userCourseVO = redisCacheUtil.queryWithPassThroughByString(
                Values.USER_COURSE_PREFIX,
                userId,
                UserCourseVO.class,
                ()-> new UserCourseVO(userCourseMapper.selectAllByUseId(userId)),
                Values.USER_COURSE_OUT_TIME,
                TimeUnit.HOURS
        );

        //判断是否有数据
        if (userCourseVO == null) {
            return ResponseResult.USER_NOT_FOUND_COURSE;
        }

        //返回数据
        return ResponseResult.OK.put(userCourseVO);
    }

    @Override
    public ResponseResult<?> getUserPost(Long userId, Integer pageNum, Integer pageSize) {
        String minorId = pageNum + "." + pageSize;
        Map<?,?> reMap = redisCacheUtil.queryWithPassThroughByHash(
                Values.USER_POST_PREFIX,
                userId,
                minorId,
                Map.class,
                () -> {
                        Page<UserPostVO> pageInfo = new Page<>(pageNum, pageSize);
                        //查询用户的贴子
                        List<UserPostVO> userPost = userMapper.getPostByUserId(pageInfo, userId);
                        userPost.forEach((p)->{
                            String cacheKey = Values.POST_TAGS_KEY + p.getPostId();
                            if (redisUtil.isExist(cacheKey)) {
                                p.setTags((List<String>)redisUtil.getRedisObject(cacheKey, List.class));
                            } else {
                                List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(p.getPostId());
                                List<String> tagNames = new ArrayList<>();
                                for (Long tagId : tagIds) {
                                    String tagName = communityTagMapper.findById(tagId);
                                    tagNames.add(tagName);
                                }
                                redisUtil.setRedisObjectWithOutTime(cacheKey, tagNames, 3600000L); // 缓存1小时
                                p.setTags(tagNames);
                            }
                        });

                        //查询所有贴子的点赞量，所有贴子的数量，我的贴子被收藏的数量，所有的贴子的评论数量
                        UserPostInfoVO userPostAllInfo = userMapper.getUserPostAllInfo(userId);

                        //如果没有数据，返回null
                        if (userPost.isEmpty()) return null;

                        //封装数据
                        Map<String, Object> map = new HashMap<>();
                        map.put("userPost", userPost);
                        map.put("userPostAllInfo", userPostAllInfo);
                        map.put("pageInfo", pageInfo);
                        return map;
                },
                Values.USER_POST_OUT_TIME,
                TimeUnit.HOURS
        );

        //判断是否有数据
        if (reMap == null) {
            return ResponseResult.USER_NOT_FOUND_POST;
        }
        //返回数据
        return ResponseResult.OK.put(reMap);
    }

    @Override
    public ResponseResult<?> getUserCollect(Long userId, Integer pageNumber, Integer pageSize) {
        String minorId = pageNumber + "." + pageSize;
        Map<?,?> reMap = redisCacheUtil.queryWithPassThroughByHash(
                Values.USER_COLLECT_PREFIX,
                userId,
                minorId,
                Map.class,
                ()->{
                    Page<UserPostVO> pageInfo = new Page<>(pageNumber, pageSize);
                    List<UserPostVO> userCollect = userMapper.geUserCollect(pageInfo, userId);
                    userCollect.forEach((p)->{
                        String cacheKey = Values.POST_TAGS_KEY + p.getPostId();
                        if (redisUtil.isExist(cacheKey)) {
                            p.setTags((List<String>)redisUtil.getRedisObject(cacheKey, List.class));
                        } else {
                            List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(p.getPostId());
                            List<String> tagNames = new ArrayList<>();
                            for (Long tagId : tagIds) {
                                String tagName = communityTagMapper.findById(tagId);
                                if(tagName != null) {
                                    tagNames.add(tagName);
                                }
                            }
                            redisUtil.setRedisObjectWithOutTime(cacheKey, tagNames, 3600000L); // 缓存1小时
                            p.setTags(tagNames);
                        }
                    });
                    if(userCollect.isEmpty()) return null;
                    Map<String,Object> map = new HashMap<>();
                    map.put("pageInfo",pageInfo);
                    map.put("userCollect",userCollect);
                    return map;
                },
                Values.USER_COLLECT_OUT_TIME,
                TimeUnit.HOURS
        );
        if(reMap == null)
            return ResponseResult.USER_NOT_FOUND_COLLECT;
        return ResponseResult.OK.put(reMap);
    }

    @Override
    public ResponseResult<?> setUserCourse(UserCourseDTO userCourseDTO, HttpServletRequest request) throws MysqlDataTruncation {
        Long userId = userUtil.getUserInfo(request).getId();

        //通过用户id查询课程表
        UserCourse userCourse = userCourseMapper.selectAllByUseId(userId);

        //获取关键信息
        Integer weekTime = userCourseDTO.getWeekTime();

        if (userCourse == null) { //第一次添加课程表
            List<UserCourseBO> temp = new ArrayList<>();
            temp.add(new UserCourseBO(userCourseDTO));
            //排序：
            temp = temp.stream().sorted(Comparator.comparingInt(s -> s.getCourseTime().charAt(0))).collect(Collectors.toList());
            String jsonString = JSON.toJSONString(temp);
            userCourse = new UserCourse();
            switch (weekTime) {
                case 0: userCourse.setMonday(jsonString); break;
                case 1: userCourse.setTuesday(jsonString); break;
                case 2: userCourse.setWednesday(jsonString); break;
                case 3: userCourse.setThursday(jsonString); break;
                case 4: userCourse.setFriday(jsonString); break;
                case 5: userCourse.setSaturday(jsonString); break;
                case 6: userCourse.setSunday(jsonString); break;
            }
            userCourse.setUseId(userId);
            int i = userCourseMapper.insert(userCourse);
            return i <= 0 ? ResponseResult.USER_SET_COURSE_FILE : ResponseResult.OK;
        } else {  //已经添加过课程表
            /*
            每一个的基本实现为
            String monday = userCourse.getMonday();
            courseJson = getCourseJson(monday, userCourseDTO);
            userCourse.setMonday(courseJson);
            */
            switch (weekTime) {
                case 0: userCourse.setMonday(getCourseJson(userCourse.getMonday(), userCourseDTO)); break;
                case 1: userCourse.setTuesday(getCourseJson(userCourse.getTuesday(), userCourseDTO)); break;
                case 2: userCourse.setWednesday(getCourseJson(userCourse.getWednesday(), userCourseDTO)); break;
                case 3: userCourse.setThursday(getCourseJson(userCourse.getThursday(), userCourseDTO));break;
                case 4: userCourse.setFriday(getCourseJson(userCourse.getFriday(), userCourseDTO));break;
                case 5: userCourse.setSaturday(getCourseJson(userCourse.getSaturday(), userCourseDTO));break;
                case 6: userCourse.setSunday(getCourseJson(userCourse.getSunday(), userCourseDTO));break;
            }
            int i = userCourseMapper.updateById(userCourse);
            //删除缓存
            redisCacheUtil.deleteRedis(Values.USER_COURSE_PREFIX + userId);
            return i <= 0 ? ResponseResult.USER_SET_COURSE_FILE : ResponseResult.OK;
        }
    }

    private String getCourseJson(String course, UserCourseDTO userCourseDTO){
        String jsonString;
        if(MyString.isNull(course)){
            //星期还未添加
            List<UserCourseBO> temp = new ArrayList<>();
            temp.add(new UserCourseBO(userCourseDTO));
            //排序
            temp = temp.stream().sorted(Comparator.comparingInt(s -> s.getCourseTime().charAt(0))).collect(Collectors.toList());
            jsonString = JSON.toJSONString(temp);
        } else {
            //星期已经添加
            List<UserCourseBO> temp = JSON.parseArray(course, UserCourseBO.class);
            temp.add(new UserCourseBO(userCourseDTO));
            //排序
            temp = temp.stream().sorted(Comparator.comparingInt(s -> s.getCourseTime().charAt(0))).collect(Collectors.toList());
            jsonString = JSON.toJSONString(temp);
        }
        return jsonString;
    }

    @Override
    public ResponseResult<?> deleteUserCourse(Long oneCourseId, HttpServletRequest request) {
        //获取用户id
        Long userId = userUtil.getUserInfo(request).getId();

        //转化数据类型
        UserCourse userCourse = userCourseMapper.selectAllByUseId(userId);

        if(userCourse == null) return ResponseResult.USER_NOT_FOUND_COURSE;

        String monday = userCourse.getMonday();
        String tuesday = userCourse.getTuesday();
        String wednesday = userCourse.getWednesday();
        String thursday = userCourse.getThursday();
        String friday = userCourse.getFriday();
        String saturday = userCourse.getSaturday();
        String sunday = userCourse.getSunday();
        List<String> list = Arrays.asList(monday, tuesday, wednesday, thursday, friday, saturday, sunday);
        boolean flag = false;
        for(int i = 0;i < 7;i++){
            String s = list.get(i);
            if(s == null) continue;
            List<UserCourseBO> userCourseBOS = JSON.parseArray(s, UserCourseBO.class);
            int size = userCourseBOS.size();
            for(int j = 0;j < size;j++){
                UserCourseBO userCourseBO = userCourseBOS.get(j);
                if(Objects.equals(userCourseBO.getOneCourseId(), oneCourseId)){
                    userCourseBOS.remove(userCourseBOS.get(j));
                    flag = true;
                    break;
                }
            }
            if(flag) {
                String json = null;
                if(!userCourseBOS.isEmpty()){
                    json = JSON.toJSONString(userCourseBOS);
                }
                switch (i) {
                    case 0: userCourse.setMonday(json);break;
                    case 1: userCourse.setTuesday(json);break;
                    case 2: userCourse.setWednesday(json);break;
                    case 3: userCourse.setThursday(json);break;
                    case 4: userCourse.setFriday(json);break;
                    case 5: userCourse.setSaturday(json);break;
                    case 6: userCourse.setSunday(json);break;
                }
                break;
            }
        }
        int i = userCourseMapper.updateAllByCourseId(userCourse);
        //删除缓存
        redisCacheUtil.deleteRedis(Values.USER_COURSE_PREFIX + userId);
        return flag && i >= 1 ? ResponseResult.OK : ResponseResult.USER_DELETE_COURSE_FILE;
    }

    @Override
    public ResponseResult<?> updateUserCourse(UserCourseDTO userCourseDTO, HttpServletRequest request) throws MysqlDataTruncation {
        ResponseResult<?> responseResult = deleteUserCourse(userCourseDTO.getOneCourseId(), request);
        if(responseResult.getCode() != 200) return ResponseResult.USER_UPDATE_COURSE_FILE;
        ResponseResult<?> responseResult1 = setUserCourse(userCourseDTO, request);
        if(responseResult1.getCode()!= 200) return ResponseResult.USER_UPDATE_COURSE_FILE;
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> searchUser(String content, Integer pageNumber, Integer pageSize) {
        Page<SearchUserVO> pageInfo = new Page<>(pageNumber, pageSize);
        String c;
        if(content == null || content.isEmpty()) c = "%";
        else c = "%" + content + "%";
        List<SearchUserVO> searchUsers = userMapper.searchUserLike(pageInfo,c);
        HashMap<String, Object> map = new HashMap<>();
        map.put("pageInfo", pageInfo);
        map.put("searchUsers", searchUsers);
        return ResponseResult.OK.put(map);
    }
}
