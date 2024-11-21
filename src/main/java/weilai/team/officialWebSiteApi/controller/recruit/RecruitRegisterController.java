package weilai.team.officialWebSiteApi.controller.recruit;

import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import io.swagger.annotations.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.postComment.recruit.DTO.RecruitFormDTO;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * @author lzw
 * @date 2024/11/11 15:02
 * @description 作用：招新报名的控制器
 */
@RestController
@ResponseBody
@RequestMapping("/recruit/user")
@Api(tags = "招新报名", description = "")
public class RecruitRegisterController {
    /*
     * 注入招新报名的service
     */
    @Resource
    private RecruitRegisterService recruitRegisterService;

    @PostMapping(value = "/register")
    @ApiOperation(value = "招新报名")
    public ResponseResult<?> recruitRegister(@Validated RecruitFormDTO recruitFormDTO) {
        return recruitRegisterService.recruitRegister(recruitFormDTO);
    }


    @GetMapping("/sendEmailCode/{email}")
    @ApiOperation("报名发送验证码")
    @ApiImplicitParam(name = "email", value = "邮箱地址", required = true, dataType = "String")
    public ResponseResult<?> sendCaptcha(@PathVariable String email) {
        return recruitRegisterService.sendCaptcha(email);
    }

    @GetMapping("/listAllClass")
    @ApiOperation("获取所有支持报名的班级")
    public ResponseResult<?> listAllClass() {
        return recruitRegisterService.listAllClass();
    }


    @GetMapping("/a")
    @ApiOperation("获取所有支持报名的班级")
    public String up(MultipartFile file)throws Exception{
        FileInputStream fileInputStream = new FileInputStream("E:\\poi笔记.docx");
        XWPFDocument xwpfDocument = new XWPFDocument(fileInputStream);
        PdfOptions pdfOptions = PdfOptions.create();
        FileOutputStream fileOutputStream = new FileOutputStream("F:\\poi笔记.pdf");
        PdfConverter.getInstance().convert(xwpfDocument, fileOutputStream, pdfOptions);
        fileInputStream.close();
        fileOutputStream.close();
        return "成功";
    }


}
