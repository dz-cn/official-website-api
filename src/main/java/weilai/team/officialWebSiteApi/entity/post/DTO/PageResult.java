package weilai.team.officialWebSiteApi.entity.post.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageResult<T> {
    /**
     * 记录帖子总条数
     */
    private Long total;
    /**
     * 该页的帖子列表
     */
    private T data;
}
