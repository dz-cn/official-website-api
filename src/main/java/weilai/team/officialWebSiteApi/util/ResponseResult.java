package weilai.team.officialWebSiteApi.util;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@Getter
public class ResponseResult<T>{



    private final Integer code; //状态码

    private final String message;  //信息

    private final T data; //数据

    /*
    Http 状态码
     */
    public static final ResponseResult<?> OK = new ResponseResult<>(200,"请求成功","");
    public static final ResponseResult<?> Bad_Request = new ResponseResult<>(400,"请求无效或参数错误","");
    public static final ResponseResult<?> Unauthorized = new ResponseResult<>(401,"未经授权，需认证","");
    public static final ResponseResult<?> FORBIDDEN = new ResponseResult<>(403,"禁止访问","");
    public static final ResponseResult<?> NOT_FOUND = new ResponseResult<>(404,"资源未找到","");
    public static final ResponseResult<?> SERVICE_ERROR = new ResponseResult<>(500,"服务器内部错误","");

    /*
    登录修改密码逻辑状态码
     */
    public static final ResponseResult<?> LOGIN_SUCCESS = new ResponseResult<>(1000,"登录成功","");
    public static final ResponseResult<?> LOGIN_FILE = new ResponseResult<>(1001,"用户名或密码错误","");
    public static final ResponseResult<?> LOGIN_FAIL_USER_NOT_EXIST = new ResponseResult<>(1002,"用户不存在","");
    public static final ResponseResult<?> LOGIN_FAIL_NOT_ONE = new ResponseResult<>(1003,"账号已在别处登录。请重新登录","");
    public static final ResponseResult<?> EMAIL_FORMAT_ERROR = new ResponseResult<>(1004,"邮箱格式错误","");
    public static final ResponseResult<?> EMAIL_CAPTCHA_FOUND = new ResponseResult<>(1005,"验证码未过期","");
    public static final ResponseResult<?> EMAIL_CAPTCHA_NOT_FOUND = new ResponseResult<>(1006,"验证码已过期","");
    public static final ResponseResult<?> EMAIL_CAPTCHA_SEND_SUCCESS = new ResponseResult<>(1007,"验证码发送成功","");
    public static final ResponseResult<?> EMAIL_CAPTCHA_FILE = new ResponseResult<>(1008,"验证码错误","");
    public static final ResponseResult<?> UPDATE_PASSWORD_SUCCESS = new ResponseResult<>(1009,"密码修改成功","");


    /**
     * 消息状态码
     */
    public static final ResponseResult<?> NO_PERMISSION=new ResponseResult<>(4000,"没有权限删除信息","");
    public static final ResponseResult<?> SSE_CONNECTION_SUCCESS=new ResponseResult<>(4001,"sse连接成功","");
    public static final ResponseResult<?> FAILED_TO_SEND=new ResponseResult<>(4002,"发送失败","");
    public static final ResponseResult<?> NOT_FOUND_MESSAGE=new ResponseResult<>(4003,"未查找信息","");
    /**
     * 标签功能状态码
     * @param code
     * @param message
     * @param data
     */
    public static final ResponseResult<?> ADD_SUCCESS=new ResponseResult<>(5000,"帖子标签添加成功","");
    public static final ResponseResult<?> ADD_FAILURE=new ResponseResult<>(5005,"帖子标签添加失败","");
    public static final ResponseResult<?> DELETE_SUCCESS =new ResponseResult<>(5006,"帖子标签删除成功","");
    public static final ResponseResult<?> DELETE_FAILURE =new ResponseResult<>(5008,"帖子标签删除失败","");
    public static final ResponseResult<?> TAG_NOT_FOUND =new ResponseResult<>(5009,"未找到需要删除的标签","");
    public static final ResponseResult<?>PARAM_ERROR =new ResponseResult<>(50010,"传入的参数无效或不符合预期","");
    public static final ResponseResult<?>RECOMMEND_SUCCESS =new ResponseResult<>(50011,"标签推荐成功","");

    /*
    3000以上的状态码
     */
    public static final ResponseResult<?> FILE_IS_NULL = new ResponseResult<>(3001,"文件不能为空","");
    public static final ResponseResult<?> PARAM_IS_NOT_VALID = new ResponseResult<>(3002,"请求参数不合法","");

    /*
    3100以上的状态码 : 招新报名的返回验证
     */
    public static final ResponseResult<?> STUDENT_ID_IS_NOT_VALID = new ResponseResult<>(3100,"学号应该为11位数字","");
    public static final ResponseResult<?> SEX_IS_NOT_VALID = new ResponseResult<>(3101,"性别只能是男或女","");
    public static final ResponseResult<?> ALREADY_REGISTER = new ResponseResult<>(3102,"已经报过名了","");
    public static final ResponseResult<?> FILE_TYPE_ERROR = new ResponseResult<>(3103,"文件的类型不匹配","");

    private ResponseResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public <K> ResponseResult<K> put(K data) {
        return new ResponseResult<>(this.code,this.message,data);
    }
}
