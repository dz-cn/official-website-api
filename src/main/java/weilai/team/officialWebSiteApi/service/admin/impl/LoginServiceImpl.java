package weilai.team.officialWebSiteApi.service.admin.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.admin.DTO.UsernamePasswordDTO;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.admin.UserPermissionMapper;
import weilai.team.officialWebSiteApi.service.admin.LoginService;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.JWTUtil;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.Values;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
* @author 王科林
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2024-11-09 22:11:08
*/
@Service
public class LoginServiceImpl implements LoginService {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private UserMapper userMapper;

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    UserPermissionMapper userPermissionMapper;

    @Override
    public ResponseResult<?> loginByUsername(UsernamePasswordDTO usernamePasswordDTO) {
        //防护，判断是否存在有效token，如果不存在，就继续发送token，
        //如果存在，说明已经登录过了，该账号已经储存在redis里面了，因此，删除有效的token，重新登录
        User t = redisUtil.getRedisObject(Values.REDIS_TOKEN_PREFIX + usernamePasswordDTO.getUsername(), User.class);
        if(t != null){
            boolean b = redisUtil.deleteRedis(Values.REDIS_TOKEN_PREFIX + usernamePasswordDTO.getUsername());
            return b ? ResponseResult.LOGIN_FAIL_NOT_ONE : ResponseResult.LOGIN_FAIL_RE_LOGIN;
        }

        //获取用户信息
        User tempUser = userMapper.selectAllByUsername(usernamePasswordDTO.getUsername());
        if(tempUser == null){
            return ResponseResult.LOGIN_FAIL_USER_NOT_REGISTER;
        }

        //创建认证对象
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(usernamePasswordDTO.getUsername(),usernamePasswordDTO.getPassword());
        //进行认证
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);

        if(Objects.isNull(authenticate)){
            return ResponseResult.LOGIN_FAIL;
        }

        //通过 username 生成 token 并返回给前端
        User user = (User) authenticate.getPrincipal();
        String username = user.getUsername();
        String token = JWTUtil.createToken(username);

        //将用户信息存入redis中，以 token为键，用户信息对象的json为值
        boolean b = redisUtil.setRedisObjectWithOutTime(Values.REDIS_TOKEN_PREFIX + username, user, Values.OUT_TIME);
        //获取用户权限，并将权限存入redis中
        List<GrantedAuthority> authorityList = AuthorityUtils.createAuthorityList(userPermissionMapper.getAuthorityByUserId(user.getId()).toArray(new String[0]));
        boolean a = redisUtil.setRedisObjectWithOutTime(Values.REDIS_Authorities_PREFIX + username,authorityList,Values.OUT_TIME);


        //封装返回数据信息
        TokenVO tokenVO = new TokenVO(token);

        return b && a ? ResponseResult.LOGIN_SUCCESS.put(tokenVO) : ResponseResult.LOGIN_FAIL_RE_LOGIN;
    }
}




