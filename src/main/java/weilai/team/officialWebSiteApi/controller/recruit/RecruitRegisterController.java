package weilai.team.officialWebSiteApi.controller.recruit;
import io.swagger.annotations.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.ChunkDTO;
import weilai.team.officialWebSiteApi.entity.recruit.DTO.RecruitFormDTO;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.service.recruit.RecruitRegisterService;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import javax.annotation.Resource;

import static weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum.RECRUIT;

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

    @Resource
    private FileService fileService;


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

    @GetMapping("/upload/checkFile/{object}")
    @ApiOperation("根据文件的md5+文件的后缀名检查总文件是不是已经存在(存在返回路径，不存在返回uploadId,准备开始上传分片)")
    public ResponseResult<?> checkFile(@PathVariable @ApiParam("object就是文件的MD5 + 后缀名") String object) {
        return fileService.checkFile(object);
    }

    @GetMapping("/upload/checkChunk/{object}/{uploadId}")
    @ApiOperation("返回数据库中已经存在的分片信息，前端只用上传不存在的")
    public ResponseResult<?> checkChunk(@PathVariable @ApiParam("object就是文件的MD5 + 后缀名") String object,
                                        @PathVariable @ApiParam("文件的uploadId（第一步后端返回的）") String uploadId) {
        return fileService.checkChunk(object,uploadId);
    }


    @PostMapping("/upload/uploadChunk")
    @ApiOperation("上传分片")
    public ResponseResult<?> uploadChunk(@RequestPart("file") @ApiParam("分片文件") MultipartFile file,
                                    @RequestParam("object") @ApiParam("总文件的md5 + 文件后缀名") String object,
                                    @RequestParam("uploadId") @ApiParam("上传的uploadId") String uploadId,
                                    @RequestParam("chunkIndex") @ApiParam("分片的索引") Integer chunkIndex) {
        return fileService.uploadChunk(object,chunkIndex,file,uploadId);
    }

    @PostMapping("/upload/mergeChunk/{object}/{uploadId}/{chunkCount}")
    @ApiOperation("合并分片")
    public ResponseResult<?> mergeChunk(@PathVariable@ApiParam("object就是总文件的MD5 + 后缀名") String object,
                                        @PathVariable@ApiParam("返回的uploadId") String uploadId,
                                        @PathVariable@ApiParam("总的分片数目") Integer chunkCount) {
        return fileService.mergeChunk(object,uploadId,chunkCount);
    }

}
