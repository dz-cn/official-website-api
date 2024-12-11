package weilai.team.officialWebSiteApi.entity.recruit.DTO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author lzw
 * @date 2024/12/10 19:33
 * @description 作用： 分片参数
 */
@Data
@Api(tags = "分片参数")
public class ChunkDTO {

    /*
    上传的分片文件
     */
    MultipartFile file;

    /*
    分片总数
     */
    Integer totalChunk;


    /*
    当前分片索引
     */
    Integer index;

    /*
    总的文件md5
     */
    String totalMd5;

    /*
    当前分片的md5
     */
    String chunkMd5;

}
