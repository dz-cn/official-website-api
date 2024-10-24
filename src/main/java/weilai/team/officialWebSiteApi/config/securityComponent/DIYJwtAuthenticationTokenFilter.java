package weilai.team.officialWebSiteApi.config.securityComponent;

import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.util.JWTUtil;
import weilai.team.officialWebSiteApi.util.MyString;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.Values;
import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

@Component
public class DIYJwtAuthenticationTokenFilter extends OncePerRequestFilter {

    @Resource
    private RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //获取token
        String token = request.getHeader(Values.TOKEN_PARAM_NAME);

        //判断是否携带token
        if(MyString.isNull(token)){
            //如果token不存在，直接放行
            filterChain.doFilter(request, response);
            return;
        }

        String username = null;
        try{
            //解析token
            username = JWTUtil.getInformation(token);
        } catch (ExpiredJwtException e){
            //如果token超时，就直接放行
            filterChain.doFilter(request, response);
            return;
        }

        //从redis中获取用户信息
        String redisKey = Values.REDIS_TOKEN_PREFIX + username;
        User user = redisUtil.getRedisObject(redisKey, User.class);

        //判断用户是否存在
        if(Objects.isNull(user)){
            //如果用户不存在，直接放行
            filterChain.doFilter(request, response);
            return;
        }

        //如果是已经认证的状态，调用三个参数的构造器，就把用户的详细信息放到第一个参数，第二个参数为 null
        //如果是第一次登陆（未认证状态），调用两个参数的构造器，就将用户的账号放到第一个参数，密码放到第二个参数
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());

        //存入SecurityContextHolder中，同一个请求的 SecurityContextHolder 相同，
        // 不同的请求的 SecurityContextHolder 不相同
        //因此，退出登录时，不用删除 SecurityContextHolder 中的值
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        //放行
        filterChain.doFilter(request, response);
    }
}
