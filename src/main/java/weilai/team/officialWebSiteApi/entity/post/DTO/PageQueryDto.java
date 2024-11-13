package weilai.team.officialWebSiteApi.entity.post.DTO;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分页所需条件
 */
@Data
public class PageQueryDto {
    /**
     * 每页的条数
     */
    private Integer pageSize;
    /**
     * 页数
     */
    private Integer page;
    /**
     * 帖子标题
     */
    private String title;
    /**
     * 帖子的开始时间
     */
    private LocalDateTime startTime;
    /**
     * 帖子的结束时间
     */
    private LocalDateTime endTime;
}
