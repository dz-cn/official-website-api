package weilai.team.officialWebSiteApi.util;

import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaMetadataKeys;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.springframework.http.HttpHeaders;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import weilai.team.officialWebSiteApi.entity.recruit.VO.MockMultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import java.util.regex.Matcher;

/**
 * @author lzw
 * @date 2024/11/11 10:38
 * @description 支持上传的文件的类型
 */
public class FileUtil {

    /**
     * 获取文件对应的mime类型
     *
     * @param file 文件
     * @return 返回mime类型
     */
    public static String getMimeType(File file) {
        //创建自动检测解析器
        AutoDetectParser parser = new AutoDetectParser();
        //设置解析器
        parser.setParsers(new HashMap<MediaType, Parser>());
        //创建元数据
        Metadata metadata = new Metadata();
        //添加文件名
        metadata.add(TikaMetadataKeys.RESOURCE_NAME_KEY, file.getName());
        //因为tika判断的是file，所以要将multipartFile转化成输入流
        try (InputStream stream = Files.newInputStream(file.toPath())) {
            // 解析文件流，获取文件的元数据信息
            parser.parse(stream, new DefaultHandler(), metadata, new ParseContext());
        } catch (IOException e) {
            // 捕获IO异常并记录错误日志
            LogUtil.Error("文件类型识别失败 - IO异常", e);
        } catch (TikaException e) {
            // 捕获Tika异常并记录错误日志，然后抛出运行时异常
            LogUtil.Error("文件类型识别失败 - Tika异常", e);
        } catch (SAXException e) {
            // 捕获SAX异常并记录错误日志，然后抛出运行时异常
            LogUtil.Error("文件类型识别失败 - SAX异常", e);
        }
        return metadata.get(HttpHeaders.CONTENT_TYPE);
    }


    /**
     * 判断是否是我们想要的文件类型
     *
     * @param multipartFile 文件
     * @param fileType      文件类型的枚举
     * @return true 是   false 否
     */
    public static boolean isExpectedFileType(MultipartFile multipartFile, FileTypeEnum fileType) {
        //将MultipartFile转化为File
        File file = new File(Objects.requireNonNull(multipartFile.getOriginalFilename()));
        try (FileOutputStream fos = new FileOutputStream(file);
             InputStream is = multipartFile.getInputStream()) {
            int len;
            byte[] buffer = new byte[1024];
            while ((len = is.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
        } catch (IOException e) {
            LogUtil.Error("文件从MultipartFile转化为File转换失败", e);
        }
        String type = getMimeType(file);
        LogUtil.info(FileUtil.class + "文件类型识别结果：" + type);
        //对比对应的文件类型的mime
        Matcher m = fileType.getPattern().matcher(type);
        //最后删除文件
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException e) {
            LogUtil.Error("文件删除失败", e);
        }
        return m.matches();
    }

    /**
     * 获取文件后缀
     *
     * @param fileName 文件名
     * @return 返回后缀名称
     */
    public static String getFileSuffix(String fileName) {
        if (StringUtils.isEmpty(fileName)) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            // 没有找到点，或者点是字符串的最后一个字符（例如 ".txt" 这样的文件名是不合法的，但 "." 是）
            return "";
        }
        return fileName.substring(dotIndex + 1);
    }


    /**
     * 将文件转化为MultipartFile
     * @param file 文件
     * @return 返回结果 ,发生错误返回null
     */
    public static MultipartFile FileToMultipartFile(File file) {
        try {
            Path path = Paths.get(file.getAbsolutePath());
            String name = file.getName();
            String originalFileName = file.getName();
            String contentType = Files.probeContentType(path);
            LogUtil.info(FileUtil.class + "文件类型识别结果：" + contentType);
            byte[] content = null;
            try {
                content = Files.readAllBytes(path);
            } catch (final IOException e) {
                LogUtil.Error("文件读取失败", e);
                return null;
            }
            return new MockMultipartFile(name, content, originalFileName, contentType);
        } catch (IOException e) {
            LogUtil.Error("文件转化为MultipartFile失败", e);
            return null;
        }
    }


    /**
     * 将word转化为pdf
     *
     * @param file 文件
     * @return 返回转化后的文件，返回null代表转化失败
     */
    public static MultipartFile wordToPdf(MultipartFile file) {
        if (ObjectUtils.isEmpty(file)) {
            return null;
        }
        File pdfFile = null;
        try {
            InputStream fileInputStream = file.getInputStream();
            XWPFDocument xwpfDocument = new XWPFDocument(fileInputStream);
            PdfOptions pdfOptions = PdfOptions.create();
            //将word文件转化为pdf文件
            FileOutputStream fileOutputStream = new FileOutputStream("报名文件.pdf");
            PdfConverter.getInstance().convert(xwpfDocument, fileOutputStream, pdfOptions);
            pdfFile = new File("报名文件.pdf");
            //将pdf文件转化为multipartFile
            MultipartFile multipartFile = FileToMultipartFile(pdfFile);
            return new MockMultipartFile(pdfFile.getName(), Files.readAllBytes(pdfFile.toPath()), pdfFile.getName(), "application/pdf");
        } catch (Exception e) {
            LogUtil.Error("word转化为pdf失败！", e);
            return null;
        }finally {
            try {
                Files.deleteIfExists(pdfFile.toPath());
            } catch (IOException e) {
                LogUtil.Error("文件删除失败", e);
            }
        }
    }


    /**
     * 截取对象,从文件的url路径中截取bucket的名字
     * @return 返回object的路径
     */
    public static String subStringObject(String filePath){
        String result = "";
        String[] parts = filePath.split("/");
        if (parts.length > 4) {
            result = String.join("/", Arrays.copyOfRange(parts, 4, parts.length));
        }
        return result;


    }

}
