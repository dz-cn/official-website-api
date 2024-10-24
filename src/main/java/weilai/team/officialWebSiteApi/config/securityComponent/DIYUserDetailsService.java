package weilai.team.officialWebSiteApi.config.securityComponent;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class DIYUserDetailsService implements UserDetailsService {

    @Resource
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectAllByUsername(username);
        if(Objects.isNull(user)){
            throw new UsernameNotFoundException(username + " 不存在!");
        }
        return user;
    }
}
