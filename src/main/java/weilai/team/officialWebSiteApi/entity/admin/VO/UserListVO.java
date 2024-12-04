package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.Data;

import java.util.ArrayList;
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

        public void setAuthority(String authority){
                if(authority != null) this.authority = Arrays.asList(authority.split(","));
                else this.authority = new ArrayList<>();
        }
}
