package weilai.team.officialWebSiteApi.util;

public final class Values {
    /**
     * # JWT的基础信息
     *   key: 安全密钥
     *   JWTKey: 加密密钥
     *   outTime:设置每个账号的超时时间
     *   tokenParamName: 'token' # 用户令牌验证的参数名
     */
    public static final String KEY = "dx5frb8yn67klop2dzqpmdiencsurv5*";
    public static final String JWT_KEY = "81e78eac24ab4a2d8eb28fd8038eaf42";
    public static final Long OUT_TIME = 600000L;
    public static final String TOKEN_PARAM_NAME = "token";
    public static final String REDIS_TOKEN_PREFIX = "token: "; // 存储在redis中的token的前缀
    public static final String REDIS_Authorities_PREFIX = "Authorities: "; // 存储在redis中的权限的前缀



}
