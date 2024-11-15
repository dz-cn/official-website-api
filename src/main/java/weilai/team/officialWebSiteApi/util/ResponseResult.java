package weilai.team.officialWebSiteApi.util;

import lombok.Getter;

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
    public static final ResponseResult<?> Forbidden = new ResponseResult<>(403,"禁止访问","");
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
    public static final ResponseResult<?> EMAIL_CAPTCHA_FILE = new ResponseResult<>(1007,"验证码错误","");
    public static final ResponseResult<?> UPDATE_PASSWORD_SUCCESS = new ResponseResult<>(1007,"验证码错误","");

    /*
      帖子状态码
     */
    public static final ResponseResult<?> POST_PUT_SUCCESS =  new ResponseResult<>(2000,"发表成功","");
    public static final ResponseResult<?> POST_PUT_FAIL =  new ResponseResult<>(2001,"发表失败","");
    public static final ResponseResult<?> POST_DELETE_SUCCESS =  new ResponseResult<>(2002,"删除成功","");
    public static final ResponseResult<?> POST_DELETE_FAIL =  new ResponseResult<>(2003,"删除失败","");
    public static final ResponseResult<?> POST_ID_ISNULL= new ResponseResult<>(2004,"该帖子不存在","");
    public static final ResponseResult<?> UPDATE_FAIL = new ResponseResult<>(2005,"修改失败","");
    public static final ResponseResult<?> UPDATE_SUCCESS = new ResponseResult<>(2006,"修改成功","");
    public static final ResponseResult<?> GET_POST_SUCCESS = new ResponseResult<>(2007,"查询成功","");
    public static final ResponseResult<?> GET_POST_FAIL= new ResponseResult<>(2008,"查询失败","");
    public static final ResponseResult<?> POST_LIKE_SUCCESS = new ResponseResult<>(2009,"点赞成功","");
    public static final ResponseResult<?> POST_LIKE_FAIL = new ResponseResult<>(2010,"点赞失败","");
    public static final ResponseResult<?> UN_LIKE_SUCCESS = new ResponseResult<>(2011,"取消点赞成功","");
    public static final ResponseResult<?> UN_LIKE_FAIL = new ResponseResult<>(2012,"取消点赞失败","");
    public static final ResponseResult<?> COLLECTION_SUCCESS = new ResponseResult<>(2013,"收藏成功","");
    public static final ResponseResult<?> COLLECTION_FAIL = new ResponseResult<>(2014,"收藏失败","");
    public static final ResponseResult<?> COLLECTION_IS_EXIST = new ResponseResult<>(2015,"已收藏","");
    public static final ResponseResult<?> DELETE_COLLECTION_SUCCESS = new ResponseResult<>(2016,"删除收藏成功","");
    public static final ResponseResult<?> DELETE_COLLECTION_FAIL = new ResponseResult<>(2017,"删除收藏失败","");
    public static final ResponseResult<?> LIKED_COLLECTION=new ResponseResult<>(2018,"您已点赞","");


    /**
     * 标签功能状态码
     * @param code
     * @param message
     * @param data
     */
    public static final ResponseResult<?> ADD_SUCCESS=new ResponseResult<>(5000,"帖子标签添加成功","");
    public static final ResponseResult<?> ADD_FAILURE=new ResponseResult<>(5005,"帖子标签添加失败","");






    private ResponseResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public <K> ResponseResult<K> put(K data) {
        return new ResponseResult<>(this.code,this.message,data);
    }
}
