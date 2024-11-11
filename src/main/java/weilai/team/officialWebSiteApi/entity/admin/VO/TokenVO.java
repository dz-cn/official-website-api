package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.Data;

/**
 * ClassName:TokenVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/11 22:53
 */
@Data
public class TokenVO {

    private String token;

    public TokenVO(String token) {
       this.token = token;
    }
}
