package weilai.team.officialWebSiteApi.entity.admin.VO;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * ClassName:EmailCodeVO
 * Description:
 *
 * @Author:独酌
 * @Create:2024/11/12 8:42
 */
@Data
public class EmailCodeVO {
    private final String code;

    public EmailCodeVO(String code) {
        this.code = code;
    }
}
