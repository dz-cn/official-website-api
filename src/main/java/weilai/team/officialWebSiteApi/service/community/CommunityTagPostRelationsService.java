package weilai.team.officialWebSiteApi.service.community;

import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTagPostRelations;
import com.baomidou.mybatisplus.extension.service.IService;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
* @author Administrator
* @description 针对表【community_tag_post_relations】的数据库操作Service
* @createDate 2024-11-10 09:36:47
*/

public interface CommunityTagPostRelationsService extends IService<CommunityTagPostRelations> {

    ResponseResult addTagById(Integer postId, String[] tagNames);

    ResponseResult deleteByIdAndTagName(Integer postId, String tagName);


    ResponseResult recommendByUserId(Long[] postIds);
}
