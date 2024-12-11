package weilai.team.officialWebSiteApi.service.recruit;

import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ChunkDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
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


    /**
     * 删除一个文件
     * @param filePath 文件的路径
     */
    void deleteFile(String filePath);



    /**
     * 删除多个文件文件
     * @param filePaths 文件的路径
     */
    void deleteFiles(List<String> filePaths);


    /**
     * excel文件导入，要求文件必须是excel文件
     * @param file  要导入的文件
     * @return 返回结果
     */
    ResponseResult<?> uploadExcelFile(MultipartFile file);

    /**
     * 检查文件是否存在
     * @param object
     * @return 返回结果
     */
    ResponseResult<?> checkFile(String object);


    /**
     * 检查分片是否存在
     * @param object
     * @param
     * @return
     */
    ResponseResult<?> checkChunk(String object,String uploadId);

    /**
     * 上传分片
     * @param totalMd5
     * @param chunkIndex
     * @param file
     * @return
     */
    ResponseResult<?> uploadChunk(String totalMd5, Integer chunkIndex, MultipartFile file,String uploadId);

    /**
     * 合并分片
     * @param object
     * @return
     */
    ResponseResult<?> mergeChunk(String object,String uploadId,Integer chunkCount);
}
