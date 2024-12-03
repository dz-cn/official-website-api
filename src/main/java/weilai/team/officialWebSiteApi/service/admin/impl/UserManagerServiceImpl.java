package weilai.team.officialWebSiteApi.service.admin.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserCourse;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserPermission;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UpdateTeamUserInfoDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.TeamAbleVO;
import weilai.team.officialWebSiteApi.entity.admin.VO.TeamUserListVO;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserListVO;
import weilai.team.officialWebSiteApi.mapper.admin.UserCourseMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserPermissionMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import weilai.team.officialWebSiteApi.service.admin.UserManagerService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ClassName:UserManagerServiceImpl
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/2 9:51
 */
@Service
public class UserManagerServiceImpl implements UserManagerService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserPermissionMapper userPermissionMapper;

    @Resource
    private PostMapper postMapper;

    @Resource
    private UserCourseMapper userCourseMapper;

    @Resource
    private UserCollectMapper userCollectMapper;

    @Override
    public ResponseResult<?> getUserList(Integer pageNumber, Integer pageSize) {
        Page<UserListVO> pageInfo = new Page<>(pageNumber, pageSize);
        List<UserListVO> userList = userMapper.getUserList(pageInfo);
        Map<String,Object> map = new HashMap<>();
        map.put("pageInfo",pageInfo);
        map.put("userList",userList);
        return ResponseResult.OK.put(map);
    }

    @Override
    public ResponseResult<?> setUserAuthorities(Long userId, Integer authority) {
        //判断用户是否存在
        User user = userMapper.selectById(userId);
        if(user == null){
            return ResponseResult.USER_NOT_FOUND;
        }

        //解析权限
        String authorityStr = null;
        switch (authority){
            case 1: authorityStr = "ordinary";break; //查看社区权，个人资料，消息
            case 2: authorityStr = "Address_book_permissions";break; //通讯录、概况权限
            case 3: authorityStr = "community_admin";break; //社区管理权限
            case 4: authorityStr = "recruit_admin";break; //招新管理权限
            case 5: authorityStr = "admin_plus";break; //权限管理的权限
        }

        //判断权限是否存在
        if(authorityStr == null){
            return ResponseResult.USER_AUTHORITY_ERROR;
        }

        //创建权限对象
        UserPermission userPermission = new UserPermission();
        userPermission.setUserId(userId);
        userPermission.setAuthority(authorityStr);
        int insert = userPermissionMapper.insert(userPermission);

        return insert <= 0 ? ResponseResult.SERVICE_ERROR : ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteUserAuthorities(Long userId, Integer authority) {
        //判断用户是否存在
        User user = userMapper.selectById(userId);
        if(user == null){
            return ResponseResult.USER_NOT_FOUND;
        }

        //解析权限
        String authorityStr = null;
        switch (authority){
            case 1: authorityStr = "ordinary";break; //查看社区权，个人资料，消息
            case 2: authorityStr = "Address_book_permissions";break; //通讯录、概况权限
            case 3: authorityStr = "community_admin";break; //社区管理权限
            case 4: authorityStr = "recruit_admin";break; //招新管理权限
            case 5: authorityStr = "admin_plus";break; //权限管理的权限
        }

        //判断权限是否存在
        if(authorityStr == null){
            return ResponseResult.USER_AUTHORITY_ERROR;
        }

        int i = userPermissionMapper.deleteByUserIdAndAuthority(userId, authorityStr);

        return i <= 0 ? ResponseResult.USER_AUTHORITY_ERROR : ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> getUserListByGroup(String grade, String group, Integer pageNumber, Integer pageSize) {
        //查询
        Page<User> pageInfo = new Page<>(pageNumber, pageSize);
        List<User> users = userMapper.selectAllByGradeAndGroup(pageInfo,grade, group);
        List<TeamUserListVO> teamUserList = new ArrayList<>();
        users.forEach((u)->teamUserList.add(new TeamUserListVO(u)));

        //返回数据
        Map<String,Object> map = new HashMap<>();
        map.put("teamUserList",teamUserList);
        map.put("pageInfo",pageInfo);

        return ResponseResult.OK.put(map);
    }

    @Override
    public ResponseResult<?> getTeamUserList(Integer pageNumber, Integer pageSize) {
        //查询数量
        Long userCount = userMapper.getUserCount();

        //查询团队的概况
        List<TeamAbleVO> teamAble = userMapper.getTeamAble();

        //查询团队的用户
        Page<User> pageInfo = new Page<>(pageNumber, pageSize);
        List<User> users = userMapper.selectAll(pageInfo);
        List<TeamUserListVO> teamUserList = new ArrayList<>();
        users.forEach((u)-> teamUserList.add(new TeamUserListVO(u)));

        //返回数据
        Map<String,Object> map = new HashMap<>();
        map.put("userCount",userCount);
        map.put("teamAble",teamAble);
        map.put("teamUserList",teamUserList);
        map.put("pageInfo",pageInfo);

        return ResponseResult.OK.put(map);
    }

    @Override
    public ResponseResult<?> modifyTeamUserInfo(UpdateTeamUserInfoDTO updateTeamUserInfoDTO) {
        Long id = updateTeamUserInfoDTO.getId();
        User user = userMapper.selectById(id);
        if(user == null) return ResponseResult.USER_NOT_FOUND;

        String name = updateTeamUserInfoDTO.getName();
        String group = updateTeamUserInfoDTO.getGroup();
        String grade = updateTeamUserInfoDTO.getGrade();
        String clazz = updateTeamUserInfoDTO.getClazz();
        String studyId = updateTeamUserInfoDTO.getStudyId();

        if(name != null && !name.isEmpty()) user.setName(name);
        if(group!= null &&!group.isEmpty()) user.setGroup(group);
        if(grade!= null &&!grade.isEmpty()) user.setGrade(grade);
        if(clazz!= null &&!clazz.isEmpty()) user.setClazz(clazz);
        if(studyId!= null &&!studyId.isEmpty()) user.setStudyId(studyId);

        int i = userMapper.updateById(user);
        return i <= 0 ? ResponseResult.SERVICE_ERROR : ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> deleteTeamUserInfo(List<Long> id) {
        if(id == null || id.isEmpty()) return ResponseResult.USER_NOT_FOUND;
        //删除用户
        int i = userMapper.deleteBatchIds(id);
        //删除用户贴子
        postMapper.deleteByUserIdIn(id);
        //删除用户的收藏
        userCollectMapper.deleteByUserIdIn(id);
        //删除用户的权限
        userPermissionMapper.deleteByUserIdIn(id);
        //删除用户的课程表
        userCourseMapper.deleteByUseIdIn(id);
        return i <= 0 ? ResponseResult.SERVICE_ERROR : ResponseResult.OK;
    }
}
