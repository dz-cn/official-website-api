package weilai.team.officialWebSiteApi.service.admin;

import weilai.team.officialWebSiteApi.entity.admin.VO.CheckInfoVO;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * ClassName:AttendanceManagementService
 * Description:
 *
 * @Author:独酌
 * @Create:2025/3/11 10:55
 */
public interface AttendanceManagementService {

    ResponseResult<?> getCheckInfoByTimeSpan(Date from, Date to, List<String> group, Long pageNumber, Long pageSize);

}
