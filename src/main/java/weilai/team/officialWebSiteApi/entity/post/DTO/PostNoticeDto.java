package weilai.team.officialWebSiteApi.entity.post.DTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class PostNoticeDto {

    private Long noticeId;

    private  String title;

    private String content;

    private Long userId;

    private Date createAt;

    private List<String> noticeUrls;

}
