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
