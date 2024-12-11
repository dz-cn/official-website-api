package weilai.team.officialWebSiteApi.entity.recruit.VO;

import lombok.Data;

/**
 * @author lzw
 * @date 2024/12/10 21:00
 * @description 作用：返回文件的分片信息
 */
@Data

public class ChunkVO {

    private String index;

    private String totalMd5;

    private String bucket;

    private String object;

}
