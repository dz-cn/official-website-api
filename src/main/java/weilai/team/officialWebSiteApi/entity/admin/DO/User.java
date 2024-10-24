package weilai.team.officialWebSiteApi.entity.admin.DO;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@TableName(value ="user")
@Data
@Component
public class User implements Serializable, UserDetails {
    /**
     * 主键自增
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 账户 （约束：不可重复
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 昵称，（约束：不可重复）
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String headPortrait;

    /**
     * 性别 男/女，（默认 男）
     */
    private String sex;

    /**
     * 年龄，（默认 18岁）
     */
    private Integer age;

    /**
     * user  限制访问接口，（默认 user）
     */
    private String role;

    /**
     * 是否违规： 0 没有违规 ；1 举报违规；2 违规，（默认 0）
     */
    private Integer isLegitimate;

    /**
     * 虚拟货币，（默认 0）
     */
    private Integer money;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 75894375L;

    public User() {
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        /*这里要自己拼接 ROLE_ + role
         * ROLE_ ： 是固定的
         * */
        List<SimpleGrantedAuthority> list  = new ArrayList<>();
        list.add(new SimpleGrantedAuthority("ROLE_" + role));
        return list;
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}