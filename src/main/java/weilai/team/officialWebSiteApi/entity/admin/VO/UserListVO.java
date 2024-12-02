package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * ClassName:UserListVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/12/2 10:03
 */
@Data
public class UserListVO {
        private Long id;

        private String username;

        private String name;

        private String sex;

        private List<String> authority;

        public List<String> setAuthority(String authority){
                if(authority != null) return this.authority = Arrays.asList(authority.split(","));
                else return null;
        }
}
