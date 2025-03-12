package weilai.team.officialWebSiteApi.service.admin.impl;

import com.aliyun.dingtalkoauth2_1_0.Client;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teaopenapi.models.Config;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiAttendanceListRequest;
import com.dingtalk.api.request.OapiUserListsimpleRequest;
import com.dingtalk.api.request.OapiV2DepartmentListsubidRequest;
import com.dingtalk.api.response.OapiAttendanceListResponse;
import com.dingtalk.api.response.OapiUserListsimpleResponse;
import com.dingtalk.api.response.OapiV2DepartmentListsubidResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DTO.DingIDDTO;
import weilai.team.officialWebSiteApi.entity.admin.VO.CheckInfoVO;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.service.admin.AttendanceManagementService;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.Values;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * ClassName:AttendanceManagementServiceImpl
 * Description:
 *
 * @Author:独酌
 * @Create:2025/3/11 10:55
 */
@Service
@Slf4j
public class AttendanceManagementServiceImpl implements AttendanceManagementService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RedisUtil redisUtil;

    private static String accessToken;

    @Override
    public ResponseResult<?> getCheckInfoByTimeSpan(Date from, Date to, List<String> group, Long pageNumber, Long pageSize) {
        if(checkIsOutTime()) {
            // 已经过期
            String andSaveAccessToken = getAndSaveAccessToken();
            if(andSaveAccessToken == null) {
                return ResponseResult.DING_ERROR_DING_LONG;
            }
        }

        List<DingIDDTO> dingIDByGroup = userMapper.getDingIDByGroup(group);
        List<String> dingUserIdList = new ArrayList<>();
        Map<String,String> map = new HashMap<>();
        for (DingIDDTO dingIDDTO : dingIDByGroup) {
            dingUserIdList.add(dingIDDTO.getDingID());
            map.put(dingIDDTO.getDingID(),dingIDDTO.getName() + "." + dingIDDTO.getGroup());
        }
        List<OapiAttendanceListResponse.Recordresult> checkInfo = getCheckInfo(from, to, dingUserIdList, pageNumber, pageSize);
        if(checkInfo != null) {
            List<CheckInfoVO> checkInfoVOList = new ArrayList<>();
            for (OapiAttendanceListResponse.Recordresult recordresult : checkInfo) {
                String userId = recordresult.getUserId();
                String s = map.get(userId);
                String[] split = s.split("\\.");
                String tempName = split[0];
                String tempGroup = split[1];
                CheckInfoVO checkInfoVO = new CheckInfoVO(recordresult, tempName, tempGroup);
                checkInfoVOList.add(checkInfoVO);
            }
            return ResponseResult.OK.put(checkInfoVOList);
        }
        return ResponseResult.Bad_Request;
    }

    /*以下是类私有方法，只允许在类内使用*/
    /**
     * 获取考勤信息
     */
    private List<OapiAttendanceListResponse.Recordresult> getCheckInfo(Date from, Date to, List<String> userIdList, Long pageNumber, Long pageSize){
        try {
            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/attendance/list");
            OapiAttendanceListRequest req = new OapiAttendanceListRequest();
            req.setWorkDateFrom(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(from));
            req.setWorkDateTo(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(to));
            req.setUserIdList(userIdList);
            req.setOffset((pageNumber-1)*pageSize);
            req.setLimit(pageSize);
            OapiAttendanceListResponse rsp = client.execute(req, accessToken);
            return rsp.getRecordresult();
        } catch (Exception error) {
            log.error("获取考勤信息失败",error);
        }
        return null;
    }

    /**
     * 判断token是否过期
     * @return true 过期 false 未过期
     */
    public boolean checkIsOutTime(){
        return (accessToken = redisUtil.getRedisString(Values.ACCESS_TOKEN)) == null;
    }

    /**
     * 获取钉钉的 accessToken
     * @return accessToken
     */
    public String getAndSaveAccessToken(){
        try{
            Config config = new Config();
            config.protocol = "https";
            config.regionId = "central";
            Client client = new Client(config);
            GetAccessTokenRequest getAccessTokenRequest = new GetAccessTokenRequest()
                    .setAppKey("dingynxz5vodrvevmhdu")
                    .setAppSecret("9KnHs9PMD2H8G6zdpnySjKbydAgE2cBpb0vklg25jF8vNS_nBeaA38-Kvif_0kH0");
            GetAccessTokenResponse accessTokenTemp = client.getAccessToken(getAccessTokenRequest);
            Integer statusCode = accessTokenTemp.getStatusCode();
            if(statusCode == 200) {
                accessToken = accessTokenTemp.getBody().getAccessToken();
                redisUtil.setRedisString(Values.ACCESS_TOKEN,accessToken,Values.ACCESS_TOKEN_OUT_TIME, TimeUnit.HOURS);
                log.info("钉钉的toke获取成功！！");
                return accessToken;
            }
        } catch (Exception error) {
            log.error("获取钉钉的 accessToken 失败",error);
        }
        return null;
    }

    /**
     * 获取部门 ID 列表
     * @return 部门ID
     */
    private List<Long> getDepartmentIds(){
        try {
            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/department/listsubid");
            OapiV2DepartmentListsubidRequest req = new OapiV2DepartmentListsubidRequest();
            req.setDeptId(1L);
            OapiV2DepartmentListsubidResponse rsp = client.execute(req, "08c700c1c37034ec99e8d90a00d97692");
            return rsp.getResult().getDeptIdList();
        } catch (Exception error) {
            log.error("获取部门 ID 列表失败",error);
        }
        return null;
    }

    /**
     * 获取部门下所有的用户的简单信息
     * @param deptId 部门ID
     * @param cursor 起始位置
     * @param size 获取的数量
     * @return 用户的简单信息
     */
    private List<OapiUserListsimpleResponse.ListUserSimpleResponse> getUserSingleInfo(Long deptId,Long cursor,Long size){
        try {
            DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/user/listsimple");
            OapiUserListsimpleRequest req = new OapiUserListsimpleRequest();
            req.setDeptId(deptId);
            req.setCursor(cursor);
            req.setSize(size);
            OapiUserListsimpleResponse rsp = client.execute(req, "08c700c1c37034ec99e8d90a00d97692");
            return rsp.getResult().getList();
        } catch (Exception error) {
            log.error("获取部门 ID 列表失败",error);
        }
        return null;
    }
}
