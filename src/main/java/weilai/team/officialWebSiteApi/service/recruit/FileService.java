package weilai.team.officialWebSiteApi.service.recruit;

import javafx.scene.media.VideoTrack;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author lzw
 * @date 2024/11/11 16:18
 * @description 作用：文件上传的业务
 */
public interface FileService {


    /**
     * 作用：下载文件
     * @param filePath 文件的访问路径
     * @param response 响应
     * @return 无返回值
     */
    ResponseResult<?> downloadFile(String filePath, HttpServletResponse response);




    /**
     * 作用：上传文件,调用方在service里进行参数校验
     * @param file 要上传的文件
     * @param fileDirEnum 文件存放的目录，枚举类
     * @return 文件的访问路径
     */
    String uploadFile(MultipartFile file, FileDirEnum fileDirEnum);


    /**
     * 作用：上传多个文件
     * @param files 上传的文件
     * @param fileDirEnum 文件存放的目录，枚举类
     * @return 返回url的集合
     */
    List<String> uploadMoreFile(MultipartFile[] files,FileDirEnum fileDirEnum);


}
