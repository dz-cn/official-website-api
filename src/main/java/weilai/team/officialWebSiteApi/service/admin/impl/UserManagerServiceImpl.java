package weilai.team.officialWebSiteApi.service.admin.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DO.UserPermission;
import weilai.team.officialWebSiteApi.entity.admin.VO.UserListVO;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserPermissionMapper;
import weilai.team.officialWebSiteApi.service.admin.UserManagerService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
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
            case 1: authorityStr = "community";break;
            case 2: authorityStr = "admin";break;
            case 3: authorityStr = "community_admin";break;
            case 4: authorityStr = "recruit";break;
            case 5: authorityStr = "admin_plus";break;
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
            case 1: authorityStr = "community";break;
            case 2: authorityStr = "admin";break;
            case 3: authorityStr = "community_admin";break;
            case 4: authorityStr = "recruit";break;
            case 5: authorityStr = "admin_plus";break;
        }

        //判断权限是否存在
        if(authorityStr == null){
            return ResponseResult.USER_AUTHORITY_ERROR;
        }

        int i = userPermissionMapper.deleteByUserIdAndAuthority(userId, authorityStr);

        return i <= 0 ? ResponseResult.USER_AUTHORITY_ERROR : ResponseResult.OK;
    }
}
