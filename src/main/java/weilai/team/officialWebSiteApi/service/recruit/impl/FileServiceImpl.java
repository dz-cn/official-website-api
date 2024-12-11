package weilai.team.officialWebSiteApi.service.recruit.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.HashMultimap;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Part;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.xmlbeans.XmlException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.config.MinioConfig;
import weilai.team.officialWebSiteApi.config.MinioConfigProperties;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.recruit.DO.CustomMinioClient;
import weilai.team.officialWebSiteApi.entity.recruit.DO.FileChunk;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.UserInfoExcel;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.FileChunkMapper;
import weilai.team.officialWebSiteApi.mapper.recruit.MyFileMapper;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.util.FileUtil;
import weilai.team.officialWebSiteApi.util.LogUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.Values;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
/**
 * @author lzw
 * @date 2024/11/11 16:18
 * @description 作用：文件上传的业务
 */
@Service
public class FileServiceImpl implements FileService {

    /*
     * minio配置类
     */
    @Resource
    private MinioConfigProperties minioConfigProperties;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FileChunkMapper fileChunkMapper;


    static CustomMinioClient minioClient = new CustomMinioClient(MinioClient.builder()
            .endpoint("http://49.232.183.67:19000")
            .credentials("Z26YzL1k17sfxb9Axrx8", "aZ2CsUHpHa2Lge84g2ev8AFYbC8mHVmo8kkNQJYx")
            .build());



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
     *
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
     *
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

    /**
     * 删除一个文件
     *
     * @param filePath 文件的路径
     */
    @Override
    public void deleteFile(String filePath) {
        try {
            minioClient.removeObject(RemoveObjectArgs
                    .builder()
                    .bucket(minioConfigProperties.getBucketName())
                    .object(FileUtil.subStringObject(filePath))
                    .build());
        } catch (Exception e) {
            LogUtil.Error("删除文件失败", e);
        }
    }

    /**
     * 删除多个文件，文件路径的集合
     *
     * @param filePaths 文件的路径
     */
    @Override
    public void deleteFiles(List<String> filePaths) {
        List<DeleteObject> objects = new LinkedList<>();
        filePaths.forEach(file -> objects.add(new DeleteObject(FileUtil.subStringObject(file))));
        Iterable<Result<DeleteError>> results = minioClient.removeObjects(RemoveObjectsArgs
                .builder()
                .bucket(minioConfigProperties.getBucketName())
                .objects(objects)
                .build());
        results.forEach(result -> {
            try {
                DeleteError error = result.get();
                LogUtil.info("删除失败的文件：" + error.objectName());
            } catch (Exception e) {
                LogUtil.Error("删除文件失败", e);
            }
        });
    }

    @Override
    public ResponseResult<?> uploadExcelFile(MultipartFile file) {
        if (file == null || !FileUtil.isExpectedFileType(file, FileTypeEnum.EXCEL)) {
            return ResponseResult.FILE_TYPE_ERROR;
        }
        try {
            EasyExcel.read(file.getInputStream(), UserInfoExcel.class, new PageReadListener<UserInfoExcel>(dataList -> {
                for (UserInfoExcel userInfo : dataList) {
                    LogUtil.info("读取到一条数据" + userInfo);
                    User user = new User();
                    BeanUtils.copyProperties(userInfo, user);
                    //设置时间戳
                    user.setDingUserId(String.valueOf(System.currentTimeMillis()));
                    user.setUsername(userInfo.getStudyId());
                    user.setPassword(Values.DEFAULT_PASSWORD);
                    userMapper.insert(user);
                }
            })).sheet().doRead();
        } catch (Exception e) {
            LogUtil.Error("文件读取失败|数据插入失败", e);
            //返回服务器内部异常
            return ResponseResult.SERVICE_ERROR;
        }
        return ResponseResult.OK;
    }


    @Override
    public ResponseResult<?> checkFile(String object) {
        //如果文件不存在，直接返回uploadId
        String contentType = "application/octet-stream";
        HashMultimap<String, String> headers = HashMultimap.create();
        headers.put("Content-Type", contentType);
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(minioConfigProperties.getBucketName()).object(object).build());
            return ResponseResult.FILE_IS_EXIST;
        } catch (Exception e) {
            String uploadId = null;
            try {
                uploadId = minioClient.initMultiPartUpload(minioConfigProperties.getBucketName(), null, object, headers, null);
                return ResponseResult.FILE_IS_NOT_EXIST.put(uploadId);
            } catch (Exception ex) {
                LogUtil.Error("初始化分片上传失败！", ex);
                return ResponseResult.ERROR_CHUNK_INIT;
            }
        }
    }

    @Override
    public ResponseResult<?> checkChunk(String object, String uploadId) {
        LambdaQueryWrapper<FileChunk> queryWrapper = new QueryWrapper<FileChunk>()
                .lambda()
                .eq(FileChunk::getTotalMd5, object)
                .eq(FileChunk::getUploadId, uploadId);
        List<FileChunk> fileChunks = fileChunkMapper.selectList(queryWrapper);
        if (fileChunks.isEmpty()){
            return ResponseResult.FILE_CHUNK_NOT_EXIST;
        }
        //返回对应的分片信息
        return ResponseResult.FILE_CHUNK_EXIST.put(fileChunks);
    }


    @Override
    public ResponseResult<?> uploadChunk(String totalMd5, Integer chunkIndex, MultipartFile file,String uploadId) {
        try {
            minioClient.uploadMultiPart(minioConfigProperties.getBucketName(), null, file.getName(),file.getBytes(), (int)file.getSize(),uploadId,1,null,null);
        } catch (Exception e) {
            LogUtil.Error("分片上传失败！", e);
            return ResponseResult.ERROR_CHUNK_UPLOAD;
        }
        //分片信息入库
        FileChunk fileChunk = new FileChunk(totalMd5, chunkIndex, minioConfigProperties.getBucketName(), file.getName());
        fileChunkMapper.insert(fileChunk);
        return ResponseResult.OK;
    }

    @Override
    public ResponseResult<?> mergeChunk(String object,String uploadId,Integer chunkCount) {
        Part[] parts = new Part[chunkCount];
        // 查询上传后的分片数据。S3最大允许10000，且从1开始
        ListPartsResponse partResult = null;
        try {
            partResult = minioClient.listMultipart(minioConfigProperties.getBucketName(), null,object, 10000, 0, uploadId, null, null);
            int partNumber = 1;
            for (Part part : partResult.result().partList()) {
                parts[partNumber - 1] = new Part(partNumber, part.etag());
                partNumber++;
            }
            ObjectWriteResponse objectWriteResponse = minioClient.mergeMultipartUpload(minioConfigProperties.getBucketName(), null, object, uploadId, parts, null, null);
            StatObjectResponse statObjectResponse = minioClient.statObject(StatObjectArgs.builder().bucket(minioConfigProperties.getBucketName()).object(object).build());
        } catch (Exception e) {
            LogUtil.Error("合并分片文件失败！", e);
            return ResponseResult.MERGE_CHUNK_ERROR;
        }
        return ResponseResult.OK;
    }
}
