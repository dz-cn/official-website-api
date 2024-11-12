package weilai.team.officialWebSiteApi.service.recruit.impl;
import io.minio.*;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.config.MinioConfigProperties;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.FileUtil;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
/**
 * @author lzw
 * @date 2024/11/11 16:18
 * @description 作用：文件上传的业务
 */
@Service
public class FileServiceImpl implements FileService {

    /*
     * minioClient操作minio的客户端
     */
    @Autowired
    private MinioClient minioClient;
    /*
     * minio配置类
     */
    @Autowired
    private MinioConfigProperties minioConfigProperties;


    /**
     * 文件上传
     *
     * @param file        要上传的文件
     * @param fileType    文件的类型，枚举类
     * @param fileDirEnum 文件存放的目录，枚举类
     * @return 返回上传的结果，上传成功返回文件的url
     */
    @Override
    public ResponseResult<String> uploadFile(MultipartFile file, FileTypeEnum fileType, FileDirEnum fileDirEnum) {
        //参数校验,文件不能为空
        if (file == null || file.isEmpty() || fileType == null) {
            LogUtil.info("参数为空");
            return ResponseResult.FILE_IS_NULL.put("");
        }
        if (!FileUtil.isExpectedFileType(file, fileType)) {
            LogUtil.info("文件类型不匹配");
            return ResponseResult.FILE_TYPE_ERROR.put("");
        }
        String url = uploadFileMethod(fileDirEnum, file);
        return ResponseResult.OK.put(url);
    }

    /**
     * 文件下载
     * 比如http://49.232.183.67:19000/wlgzs-official-website/recruit/2024-11-11/
     * f094cdd2-2360-40b1-b6b3-33b22860d307eff668cd10369b30551f4029bc311cff.jpeg
     * 此时的文件名是：/recruit/2024-11-11/f094cdd2-2360-40b1-b6b3-33b22860d307eff668cd10369b30551f4029bc311cff.jpeg
     * @param filePath 文件的url
     * @param response 响应
     * @return 返回下载的结果   暂时不使用
     */
    @Override
    public ResponseResult<Void> downloadFile(String filePath, HttpServletResponse response) {
        //判断文件是不是为空
        if (StringUtils.isEmpty(filePath)) {
            return ResponseResult.NOT_FOUND.put(null);
        }
        try {
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(UUID.randomUUID() + "." + FileUtil.getFileSuffix(filePath), "UTF-8"));
            GetObjectResponse inputStream = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(minioConfigProperties.getBucketName())
                    .object(filePath)
                    .build());
            //下载bucket桶中指定的文件
            // 将输入流的内容复制到响应的输出流中
            IOUtils.copy(inputStream, response.getOutputStream());
            // 确保所有内容都被发送
            response.flushBuffer();
        } catch (Exception e) {
            LogUtil.Error("文件下载失败", e);
            throw new RuntimeException(e);
        }
        //return ResponseResult.OK.put(null);
        //这里不能在调用response返回结果了，会报错，因为minio的流是异步的，所以不能在返回结果之前就关闭流了
        return null;
    }


    /**
     * 上传文件的私有方法
     *
     * @param fileDir 文件存放的目录
     * @param file    文件
     * @return 文件的url
     */
    private String uploadFileMethod(FileDirEnum fileDir, MultipartFile file) {
        try {
            //先判断bucket是否存在，不存在就创建一个
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioConfigProperties.getBucketName()).build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioConfigProperties.getBucketName()).build());
            }
            LogUtil.info("bucket是否存在" + bucketExists);
            //命名为wlgzs-official-website/fileDir/theCurrentTime/uuid + 文件名
            String theCurrentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            UUID uuid = UUID.randomUUID();
            //加一个/表示创建一个文件夹
            String filename = fileDir.getDirName() + "/" + theCurrentTime + "/" + uuid + file.getOriginalFilename();
            LogUtil.info("生成文件的名称为" + filename);
            minioClient.putObject(PutObjectArgs.builder().
                    bucket(minioConfigProperties.getBucketName())
                    .object(filename)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    //文件上传的类型，如果不指定，那么每次访问时都要先下载文件
                    //.contentType(file.getContentType())
                    .build());
            String url = minioConfigProperties.getEndpoint() + "/" + minioConfigProperties.getBucketName() + "/" + filename;
            return url;
        } catch (Exception e) {
            LogUtil.Error("文件上传失败", e);
            throw new RuntimeException(e);
        }
    }


}
