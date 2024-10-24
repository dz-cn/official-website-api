package weilai.team.officialWebSiteApi.util;

import com.alibaba.fastjson2.JSON;

import javax.servlet.http.HttpServletResponse;

public class WebUtil {
    public static <T> void sendResponse(HttpServletResponse response,T data){
        response.reset();
        response.setContentType("application/json;charset=UTF-8");
        try {
            String json = JSON.toJSONString(data);
            response.getWriter().println(json);
            response.flushBuffer();
        } catch (Exception e) {
            LogUtil.Error("响应体写入错误！",e);
        }
    }
}
