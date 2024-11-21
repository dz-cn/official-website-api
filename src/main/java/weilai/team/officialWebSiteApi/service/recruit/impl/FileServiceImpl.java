package weilai.team.officialWebSiteApi.service.recruit.impl;

import io.minio.*;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.config.MinioConfigProperties;
import weilai.team.officialWebSiteApi.entity.postComment.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.FileUtil;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
     * 文件下载
     * 比如http://49.232.183.67:19000/wlgzs-official-website/recruit/2024-11-11/
     * f094cdd2-2360-40b1-b6b3-33b22860d307eff668cd10369b30551f4029bc311cff.jpeg
     * 此时的文件名是：/recruit/2024-11-11/f094cdd2-2360-40b1-b6b3-33b22860d307eff668cd10369b30551f4029bc311cff.jpeg
     *
     * @param filePath 文件的url
     * @param response 响应
     * @return 返回下载的结果   暂时不使用
     */
    @Override
    public ResponseResult<?> downloadFile(String filePath, HttpServletResponse response) {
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
     * 调用要判断是不是需要的类型，不是的话返回FILE_TYPE_ERROR
     * @param fileDir 文件存放的目录
     * @param file    文件
     * @return 文件的url, 返回null的话代表出现异常
     */
    @Override
    public String uploadFile(MultipartFile file, FileDirEnum fileDir) {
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
            String filename = fileDir.getDirName() + "/" + theCurrentTime + "/" + uuid + "." + FileUtil.getFileSuffix(file.getOriginalFilename());
            LogUtil.info("生成文件的名称为" + filename);
            minioClient.putObject(PutObjectArgs.builder().
                    bucket(minioConfigProperties.getBucketName())
                    .object(filename)
                    .stream(file.getInputStream(), file.getSize(), -1)
//                    文件上传的类型，如果不指定，那么每次访问时都要先下载文件
                    .contentType(file.getContentType())
                    .build());
            return minioConfigProperties.getEndpoint() + "/" + minioConfigProperties.getBucketName() + "/" + filename;
        } catch (Exception e) {
            LogUtil.Error("文件上传失败", e);
            return null;
        }
    }

    /**
     * 上传多个文件，有一个文件不符合类型就返回null
     * 调用要判断是不是需要的类型，不是的话返回FILE_TYPE_ERROR
     * @param files 上传的文件
     * @return 返回结果
     */
    @Override
    public List<String> uploadMoreFile(MultipartFile[] files, FileDirEnum fileDirEnum) {
        if (files == null) {
            return Collections.emptyList();
        }
        ArrayList<String> urlList = new ArrayList<>();
        for (MultipartFile file : files) {
            String url = uploadFile(file, fileDirEnum);
            //地址不是null，才加入集合中去
            if (url != null) {
                urlList.add(url);
            }
        }
        return urlList;
    }
}
