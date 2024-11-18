package weilai.team.officialWebSiteApi.controller.message;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import weilai.team.officialWebSiteApi.service.message.sendMessage.SseService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@Api(tags = "")
@RequestMapping("/message")
public class MessageController {

    @Resource
    SseService sseService;

    @ApiOperation("连接sse")
    @GetMapping("/addClient")
    public ResponseResult<?> addClient(HttpServletRequest request){
        return sseService.addClient(request);
    }
}
