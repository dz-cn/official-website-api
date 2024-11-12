package weilai.team.officialWebSiteApi.service.community.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTag;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTagPostRelations;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagMapper;
import weilai.team.officialWebSiteApi.service.community.CommunityTagPostRelationsService;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagPostRelationsMapper;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
* @author Administrator
* @description 针对表【community_tag_post_relations】的数据库操作Service实现
* @createDate 2024-11-10 09:36:47
*/
@Service
public class CommunityTagPostRelationsServiceImpl extends ServiceImpl<CommunityTagPostRelationsMapper, CommunityTagPostRelations>
    implements CommunityTagPostRelationsService{
@Resource
CommunityTagPostRelationsMapper communityTagPostRelationsMapper;
@Resource
CommunityTagMapper communityTagMapper;



    private static final Logger logger = LoggerFactory.getLogger(CommunityTagPostRelationsServiceImpl.class);
    @Override
    public ResponseResult addTagById(Integer postId, String[] tagNames) {
        List<CommunityTag> communityTags = new ArrayList<>();
        try {
            // 记录输入参数
            logger.info("addTagById called with postId: {} and tagNames: {}", postId, Arrays.toString(tagNames));

            // 首先，查找或创建标签
            for (String tagName : tagNames) {
                CommunityTag communityTag = communityTagMapper.findByName(tagName);
                if (communityTag == null) {
                    communityTag = new CommunityTag();
                    communityTag.setTagName(tagName);
                    communityTag.setTagUses(1);
                    communityTagMapper.insert(communityTag);
                    // ORM框架会自动更新communityTag的ID
                    // 如果需要验证，可以打印出communityTag的ID
                    logger.info("New tag created with name: {}, ID: {}", tagName, communityTag.getTid()); // 确保getId()方法存在
                } else {
                    logger.info("Existing tag found with name: {}", tagName);
                }
                communityTags.add(communityTag);
            }

            // 然后，将标签与帖子关联起来
            for (CommunityTag communityTag : communityTags) {
                communityTagPostRelationsMapper.addPostTag(postId, communityTag.getTid());
                logger.info("Tag with ID: {} associated with post ID: {}", communityTag.getTid(), postId);
            }

            // 如果一切正常，记录成功信息
            logger.info("Tags successfully added to post ID: {}", postId);
            return ResponseResult.ADD_SUCCESS;
        } catch (Exception e) {
            // 记录异常信息
            logger.error("Error adding tags to post ID: {}", postId, e);
            return ResponseResult.ADD_FAILURE;
        }
    }
}




