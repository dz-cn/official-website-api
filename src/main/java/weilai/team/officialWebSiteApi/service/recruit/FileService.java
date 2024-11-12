package weilai.team.officialWebSiteApi.service.recruit;

import javafx.scene.media.VideoTrack;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletResponse;

/**
 * @author lzw
 * @date 2024/11/11 16:18
 * @description 作用：文件上传的业务
 */
public interface FileService {

    /**
     * 作用：上传文件
     * @param file 文件
     * @param fileType 文件类型
     * @param fileDirEnum 文件存放的目录
     * @return 文件的访问路径
     */
    ResponseResult<String> uploadFile(MultipartFile file, FileTypeEnum fileType, FileDirEnum fileDirEnum);

    /**
     * 作用：下载文件
     * @param filePath 文件的访问路径
     * @param response 响应
     * @return 无返回值
     */
    ResponseResult<Void> downloadFile(String filePath, HttpServletResponse response);




}
