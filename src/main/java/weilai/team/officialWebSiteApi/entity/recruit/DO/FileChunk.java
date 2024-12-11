package weilai.team.officialWebSiteApi.entity.recruit.DO;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;

/**
* @TableName file_chunk
*/
@Data
@TableName("file_chunk")
public class FileChunk implements Serializable {

    @TableId
    @ApiModelProperty("分片id")
    private Long id;

    @ApiModelProperty("文件存储桶")
    private String bucket;

    @ApiModelProperty("上传的uploadId")
    private  String uploadId;

    @ApiModelProperty("文件路径（md5 + 文件后缀名）")
    private String object;

    /**
    * 总的md5
    */
    @ApiModelProperty("总的md5")
    private String totalMd5;
    /**
    * 分片的索引
    */
    @ApiModelProperty("分片的索引")
    private Integer chunkIndex;

    public FileChunk(String totalMd5, Integer index, String bucketName, String chunkFileFolderPath) {
        this.totalMd5 = totalMd5;
        this.chunkIndex = index;
        this.bucket = bucketName;
        this.object = chunkFileFolderPath;
    }
}
