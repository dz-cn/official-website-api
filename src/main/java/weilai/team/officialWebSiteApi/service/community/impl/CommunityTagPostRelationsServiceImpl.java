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
import weilai.team.officialWebSiteApi.util.UserUtil;

import javax.annotation.Resource;
import java.util.*;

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
                    //communityTag.setTagUses(communityTag.getTagUses()+1);
                    communityTagMapper.updateByName(tagName);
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

    @Override
    public ResponseResult deleteByIdAndTagName(Integer postId, String tagName) {
        // 参数验证
        if (postId == null || tagName == null || tagName.isEmpty()) {
            logger.error("Invalid parameters: postId={}, tagName={}", postId, tagName);
            return ResponseResult.PARAM_ERROR;
        }

        try {
            // 根据标签名称查找标签id
            CommunityTag communityTag = communityTagMapper.findByName(tagName);
            if (communityTag == null) {
                logger.error("Tag not found: tagName={}", tagName);
                return ResponseResult.TAG_NOT_FOUND;
            }
            Long tid = communityTag.getTid();
Integer tagUses=communityTag.getTagUses();
            // 根据传入的帖子id删除对应的标签关系
            communityTagPostRelationsMapper.deleteByPostIdAndTid(tid, postId);

            // 更新标签的使用次数（subByTid是减少标签使用次数的意思）
            if (tagUses>0){
                tagUses=tagUses-1;
            }else{
                tagUses=0;
            }
            communityTagMapper.subByTid(tid,tagUses);

            logger.info("Successfully deleted tag relation for postId={} and tagName={}", postId, tagName);
            return ResponseResult.DELETE_SUCCESS;
        } catch (Exception e) {
            logger.error("Error deleting tag relation for postId={} and tagName={}", postId, tagName, e);
            return ResponseResult.DELETE_FAILURE;
        }
    }

    @Override
    public ResponseResult recommendByUserId(Long[] postIds) {
        List<Long> totalTagIds = new ArrayList<>();

        // 遍历帖子ID数组
        for (Long postId : postIds) {
            // 记录日志：开始查找帖子ID对应的标签ID
            logger.info("开始查找帖子ID {} 对应的标签ID", postId);

            // 获取当前帖子ID对应的标签ID列表
            List<Long> tempTagIds = communityTagPostRelationsMapper.findTagIds(postId);

            // 记录日志：找到的标签ID数量
            logger.info("帖子ID {} 找到了 {} 个标签ID", postId, tempTagIds.size());

            // 将标签ID列表添加到总标签ID列表中（去重可以在这里处理，也可以稍后处理）
            totalTagIds.addAll(tempTagIds);

            // 如果需要立即去重，可以使用Set，但这里为了保持原始逻辑，我们先不处理
            // 注意：如果后续逻辑需要唯一标签ID，则应在返回前处理去重
        }

        // 准备响应数据
        //Map<String, Object> responseData = new HashMap<>();
       // responseData.put("推荐标签", totalTagIds);

        // 记录日志：返回响应结果前的总标签ID数量（可选）
        logger.info("总共找到了 {} 个标签ID用于推荐", totalTagIds.size());

        // 返回响应结果
        return ResponseResult.RECOMMEND_SUCCESS.put(totalTagIds);
    }

}




