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
    /**
     * 根据帖子的id给帖子添加标签
     * @param postId 帖子id
     * @param tagNames 标签名称
     * @return  添加标签成功的信息
     */
    @Override
    public ResponseResult<?> addTagById(Long postId, String[] tagNames) {
        List<CommunityTag> communityTags = new ArrayList<>();
        try {
            // 记录输入参数
            logger.info("addTagById called with postId: {} and tagNames: {}", postId, Arrays.toString(tagNames));
            //首先，通过postId查询这篇文章的标签数目，如果标签数目大于5，则不被允许继续添加标签
            int count=communityTagPostRelationsMapper.selectCountByPostId(postId);
            if (count>=5){
                return ResponseResult.ADD_FAIL;
            }else {
                // 查找或创建标签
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
            }
        } catch (Exception e) {
            // 记录异常信息
            logger.error("Error adding tags to post ID: {}", postId, e);
            return ResponseResult.ADD_FAILURE;
        }
    }

    /**
     * 根据帖子的id和要删除的标签的名称来删除文章的标签
     * @param postId  帖子id
     * @param tagName  标签名称
     * @return 删除成功的信息
     */
    @Override
    public ResponseResult<?> deleteByIdAndTagName(Long postId, String tagName) {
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
    /**
     * 根据用户使用过的标签进行推荐
     * @param  postIds  帖子id
     * @return  推荐的标签
     */
    @Override
    public ResponseResult<?> recommendByUserId(Long[] postIds) {
        List<Long> totalTagIds = new ArrayList<>();
        Set<String> tagNames = new LinkedHashSet<>(); // 使用LinkedHashSet以保持顺序并避免重复
        List<String> hotTagNames = communityTagMapper.findRecommend();

        // 遍历帖子ID数组
        for (Long postId : postIds) {
            // 记录日志：开始查找帖子ID对应的标签ID
            logger.info("开始查找帖子ID {} 对应的标签ID", postId);

            // 获取当前帖子ID对应的标签ID列表
            List<Long> tempTagIds = communityTagPostRelationsMapper.findTagIds(postId);

            // 记录日志：找到的标签ID数量
            logger.info("帖子ID {} 找到了 {} 个标签ID", postId, tempTagIds.size());

            // 将标签ID列表添加到总标签ID列表中（去重可以在数据库查询层面或后续处理）
            totalTagIds.addAll(tempTagIds);
        }

        // 根据总标签ID列表获取标签名，并添加到tagNames集合中（自动去重）
        for (Long totalTagId : totalTagIds) {
            String tagName = communityTagMapper.findById(totalTagId);
            tagNames.add(tagName); // LinkedHashSet会自动处理重复项
        }

        // 将热门标签添加到tagNames集合中（如果热门标签不在totalTagIds中，则会被添加；如果已存在，则不会重复添加）
        tagNames.addAll(hotTagNames);

        // 记录日志：返回响应结果前的总标签名数量（注意这里统计的是不重复的数量）
        logger.info("总共找到了 {} 个不重复的标签名用于推荐", tagNames.size());

        // 将Set转换为List（如果需要List作为返回类型的话，通常用于前端展示等场景）
        List<String> finalTagNames = new ArrayList<>(tagNames);

        // 返回响应结果，这里假设ResponseResult.RECOMMEND_SUCCESS是一个成功的响应实例，并且put方法用于添加数据
        return ResponseResult.RECOMMEND_SUCCESS.put(finalTagNames);
    }
    /**
     * 关联帖子列表
     * @param tagName 标签名称
     * @return 使用该标签名称的所有帖子
     */
    @Override
    public ResponseResult<?> findPostByTagName(String tagName) {
        logger.info("Starting to find posts by tag name: {}", tagName);

        // 根据tagName获取对应的id
        Long tid = communityTagMapper.findTidByName(tagName);

        // 检查tid是否为null
        if (tid == null) {
            logger.warn("No TID found for tag name: {}", tagName);
            return ResponseResult.FAIL_FIND_POST.put("No tag found with name: " + tagName);
        }

        // 根据tid获取到对应的postid
        List<Long> postIds = communityTagPostRelationsMapper.findPostIdByTid(tid);

        // 检查postIds是否为空
        if (postIds == null || postIds.isEmpty()) {
            logger.warn("No posts found for TID: {}", tid);
            return ResponseResult.FAIL_FIND_POST.put("No posts found for tag with TID: " + tid);
        }

        // 根据postId获取所有的与该标签相关的帖子

        // 记录成功找到的文章ID
        logger.info("Found {} posts for tag name: {}", postIds.size(), tagName);

        // 返回响应结果，包含找到的文章ID
        return ResponseResult.FIND_POST.put(postIds);
    }
    /**
     *标签筛选
     */
    @Override
    public ResponseResult<List<String>>labelFiltering(String str) {
        try {
            logger.info("Filtering labels with input: {}", str);
            List<String> tagNames = communityTagMapper.getTagNamesFuzzyMatching(str);
            if (tagNames == null) {
                // 处理tagNames为null的情况，例如返回一个包含错误信息的ResponseResult对象
                logger.error("Tag names list is null for input: {}", str);
                tagNames.add("Failed to retrieve tag names");
                return ResponseResult.LABILE_FILE.put(tagNames);
            }
            logger.info("Filtered tag names: {}", tagNames);
            return ResponseResult.LABILE_FILTER.put(tagNames); // 假设LABEL_FILTER和put方法是正确的
        } catch (Exception e) {
            logger.error("Error filtering labels for input: {}", str, e);
            // 处理异常，例如返回一个包含错误信息的ResponseResult对象
            List<String>error=new ArrayList<>();
            error.add("Error occurred during label filtering");
            return ResponseResult.LABILE_FILE.put(error);
        }
    }

}




