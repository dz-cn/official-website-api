package weilai.team.officialWebSiteApi.service.post.impl;

import com.alibaba.excel.util.BooleanUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;

import weilai.team.officialWebSiteApi.entity.post.DO.Post;

import weilai.team.officialWebSiteApi.entity.post.DO.PostImages;
import weilai.team.officialWebSiteApi.entity.post.DTO.*;

import weilai.team.officialWebSiteApi.entity.post.VO.PagePostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.admin.UserMapper;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagMapper;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagPostRelationsMapper;
import weilai.team.officialWebSiteApi.mapper.post.LikeRecordMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostImagesMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentAllMapper;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentOneMapper;
import weilai.team.officialWebSiteApi.service.community.impl.CommunityTagPostRelationsServiceImpl;
import weilai.team.officialWebSiteApi.service.message.sendMessage.MessageProducer;
import weilai.team.officialWebSiteApi.service.post.PostService;

import weilai.team.officialWebSiteApi.service.recruit.FileService;
import weilai.team.officialWebSiteApi.task.PostTask;
import weilai.team.officialWebSiteApi.util.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;



import java.util.ArrayList;

import java.util.Date;
import java.util.List;


/**
 * @author 杜昱徵
 * @description 针对表【post(用户发的贴子内容)】的数据库操作Service实现
 * @createDate 2024-11-11 17:01:02
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post>
        implements PostService {
    @Resource
    private PostMapper postMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private UserUtil userUtil;
    @Resource
    private PostImagesMapper postImagesMapper;
    @Resource
    private FileService fileService;
    @Resource
    private CommunityTagPostRelationsServiceImpl communityTagPostRelationsService;
    @Resource
    private CommunityTagPostRelationsMapper communityTagPostRelationsMapper;
    @Resource
    private CommunityTagMapper communityTagMapper;
    @Resource
    private PostCommentOneMapper commentOneMapper;
    @Resource
    private PostCommentAllMapper postCommentAllMapper;
    @Resource
    private UserCollectServiceImpl userCollectService;
    @Resource
    private UserCollectMapper userCollectMapper;
    @Resource
    private PostTask pageTask;
    @Resource
    private MessageProducer messageProducer;
    @Resource
    private UserMapper userMapper;
    @Resource
    private RedisTemplate<String,Object> redisTemplate;


    /**
     * 发布帖子
     *
     * @param postDto
     */
    @Transactional
    @Override
    public ResponseResult<?> put(PostDto postDto, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        Post post = new Post();
        if(postDto.getPostAbstract() == null||postDto.getPostAbstract().length()==0) {
            //如果帖子的总字数小于100，则将帖子的总字数作为概要
            if (postDto.getPostTxt().length() <= 100) {
                postDto.setPostAbstract(postDto.getPostTxt());
            }
            else{
                //如果前端未传来帖子概要则取帖子的前100个字作为概要
                postDto.setPostAbstract(postDto.getPostTxt().substring(0, 100));
            }
        }
        else if (postDto.getPostAbstract().length() > 100) {
            //如果概要大于100个字，则截取前100个字作为概要
            postDto.setPostAbstract(postDto.getPostAbstract().substring(0, 100));
        }
        //用BeanUtils 将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto, post);
        post.setPostTime(new Date());
        //获取用户id
        post.setUserId(userInfo.getId());
        int row = postMapper.insert(post);
        Long postId = post.getId();
        //添加图片
        List<MultipartFile> images = postDto.getImages();
        //如果图片数量大于9，返回图片数量超出限制
        if (images != null && images.size() >= 9) {
            return ResponseResult.IMAGE_OUT_LIMIT;
        }
        if (images != null) {
            for (MultipartFile image : images) {
                PostImages postImages = new PostImages();
                postImages.setPostId(postId);
                //如果文件类型不正确，返回文件类型错误
                if (!FileUtil.isExpectedFileType(image, FileTypeEnum.IMAGE)) {
                    continue;
                }
                String imageUrl = fileService.uploadFile(image, FileDirEnum.POST);
                postImages.setImageUrl(imageUrl);
                //保存到数据库
                postImagesMapper.insert(postImages);
            }
        }
        if(postDto.getType()!=2){
            //添加标签
            String[] tags = postDto.getTags();
            communityTagPostRelationsService.addTagById(postId, tags);
        }
        if (postDto.getType() == 2) {
            List<String> imageUrls = postImagesMapper.getImagesByPostId(postId);
            PostNoticeDto postNoticeDto = new PostNoticeDto();
            postNoticeDto.setTitle(post.getTitle());
            postNoticeDto.setContent(post.getPostTxt());
            postNoticeDto.setUserId(post.getId());
            postNoticeDto.setCreateAt(post.getPostTime());
            postNoticeDto.setNoticeUrls(imageUrls);
            postNoticeDto.setNoticeId(postId);
            messageProducer.sendToAll(postNoticeDto,request);
        }

        return row > 0 ? ResponseResult.POST_PUT_SUCCESS : ResponseResult.POST_PUT_FAIL;
    }

    /**
     * 批量软删除帖子
     *
     * @param ids
     */
    @Override
    public ResponseResult<?> deletePostByIds(List<Long> ids, HttpServletRequest request) {
        int row=0;
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //得到post对象
        for (Long id : ids) {
            Post post = postMapper.selectPostById(id);
            if (post == null) {
                continue;
            }
            if (!post.getUserId().equals(userInfo.getId()) ) {
                Message message = new Message(userInfo.getId(), post.getUserId(), id,4, "管理员删除了您发布的博文");
                messageProducer.sendToUser(message,request);
            }
            //删除帖子的图片
            postImagesMapper.deleteImagesByPostId(id);
            //2.删除帖子对应的标签
            communityTagPostRelationsService.deleteByPostId(id);
            //进行软删除0为正常1为被删除
            post.setDeleteFlag(1);
            //保存到数据库
            row = postMapper.updateById(post);
        }
        //调用定时任务跟新数据库和redis
        pageTask.task();
        return row>0 ? ResponseResult.POST_DELETE_SUCCESS : ResponseResult.POST_DELETE_FAIL;
    }
    /**
     * 查看帖子的详细信息
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> getOnePost(Long id, HttpServletRequest request) {
        PostVo postVo = null;
        boolean isExist = redisUtil.isExist(Values.KEY_POST_VO + id);
        //如果不存在就查询数据库
        if (!isExist) {
            //获取一条帖子的详细信息
            postVo = postMapper.getById(id);
            if (postVo == null) {
                return ResponseResult.POST_ID_ISNULL;
            }
            //每访问一次访问量加1
            postVo.setViewCount(postVo.getViewCount() + 1);
            //设置有效期为3天
            redisUtil.setRedisObjectWithOutTime(Values.KEY_POST_VO + id, postVo, Values.POST_OUT_TIME);
        } else {
            //如果存在就直接从redis中获取数据
            postVo = (PostVo) redisUtil.getRedisObject(Values.KEY_POST_VO + id, PostVo.class);
            postVo.setViewCount(postVo.getViewCount() + 1);
            redisUtil.setRedisObject(Values.KEY_POST_VO + id, postVo);
        }
        //添加用户信息
        Long userId = postVo.getUserId();
        //获取发布帖子de用户信息
        User user = userMapper.selectById(userId);
        //添加用户头像和昵称
        postVo.setHeadPortrait(user.getHeadPortrait());
        postVo.setName(user.getName());
        //储存到set中方便进行定时任务
        keyPostVoSet.add(Values.KEY_POST_VO + id);
        //添加图片
        List<String> images = postImagesMapper.getImagesByPostId(id);
        postVo.setPostImg(images);
        //显示标签
        List<String> tagNames = this.getPostTagsFromCache(id);
        postVo.setPostTags(tagNames);
        //获取评论数
        //获取评论数
        Integer commentCount = getCommentCountFromCache(id);
        postVo.setCommentCount(commentCount);
        //判断是否点赞
        Boolean isLike = this.isLike(id, request);

        //判断是否收藏
        Boolean isCollect = this.isCollectFromCache(id, request);
        //查询收藏数
        Integer collectCount = this.getCollectCountFromCache(id);
        postVo.setIsLike(isLike);
        postVo.setIsCollect(isCollect);
        postVo.setCollectCount(collectCount);
        //将访问量添加到redis中
        redisUtil.setRedisObject(Values.KEY_VIEW_COUNT + id, postVo.getViewCount());
        keyViewCountSet.add(Values.KEY_VIEW_COUNT + id);
        //如果访问量大于等于10000则更新数据库
        Integer redisObject = redisUtil.getRedisObject(Values.KEY_VIEW_COUNT + id, Integer.class);
        if (redisObject % 10000 == 0) {
            postMapper.updateViewCountById(postVo.getViewCount(), id);
            //更新完数据库后删除redis中的数据
            redisUtil.deleteRedis(Values.KEY_VIEW_COUNT + id);
            redisUtil.deleteRedis(Values.KEY_POST_VO + id);
        }
        return ResponseResult.GET_POST_SUCCESS.put(postVo);
    }

    /**
     * 根据id修改帖子的信息
     *
     * @param postDto
     */
    @Override
    public ResponseResult<?> updatePostById(UpdatePostDto postDto, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //查询是否为发布者如果不是则返回修改失败
        Post post1 = postMapper.selectPostById(postDto.getId());
        if (!post1.getUserId().equals(userInfo.getId())) {
            return ResponseResult.UPDATE_FAIL;
        }
        //修改帖子图片
        //先删除帖子图片
        postImagesMapper.deleteImagesByPostId(postDto.getId());
        //再添加图片
        List<MultipartFile> images = postDto.getPostImages();
        //如果图片数量大于9，返回图片数量超出限制
        if (images != null && images.size() >= 9) {
            return ResponseResult.IMAGE_OUT_LIMIT;
        }
        if (images != null) {
            for (MultipartFile image : images) {
                PostImages postImages = new PostImages();
                postImages.setPostId(postDto.getId());
                //如果文件类型不正确，返回文件类型错误
                if (!FileUtil.isExpectedFileType(image, FileTypeEnum.IMAGE)) {
                    continue;
                }
                String imageUrl = fileService.uploadFile(image, FileDirEnum.POST);
                postImages.setImageUrl(imageUrl);
                //保存到数据库
                postImagesMapper.insert(postImages);
            }
        }
        //修改标签
        //1.查询修改传过来的标签
        List<String> postTags = postDto.getPostTags();
        //2.删除帖子对应的标签
        communityTagPostRelationsService.deleteByPostId(postDto.getId());
        //3.添加新的标签
        if (postTags != null){
            String[] tags = postTags.toArray(new String[0]);
            communityTagPostRelationsService.addTagById(postDto.getId(), tags);
        }
        //创建一个post对象
        Post post = new Post();
        //将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto, post);
        return postMapper.updateById(post) > 0 ? ResponseResult.UPDATE_SUCCESS : ResponseResult.UPDATE_FAIL;
    }
    /**
     * 分页查询帖子列表
     *
     * @param pageQueryDto
     */
    @Override
    public ResponseResult<?> pageQuery(PageQueryDto pageQueryDto, HttpServletRequest request) {
        // 如果类型为空则默认为综合
        if (pageQueryDto.getType()==null){
            pageQueryDto.setType(0);
        }
        //如果类型不为1，3，4则显示不存在改类型
        if(pageQueryDto.getType()!=0 && pageQueryDto.getType() != 1 && pageQueryDto.getType() != 3 && pageQueryDto.getType() != 4){
            return ResponseResult.TYPE_NOT_EXIST;
        }
        //缓存分页查询的结果
        String cacheKey = Values.PAGE_KEY + pageQueryDto.getPage() + ":" + pageQueryDto.getPageSize() + ":" + pageQueryDto.getType()+":"+pageQueryDto.getCondition()+":"+pageQueryDto.getSort();
        if (redisUtil.isExist(cacheKey)) {
            Page page =  redisUtil.getRedisObject(cacheKey, Page.class);
            return ResponseResult.GET_POST_SUCCESS.put(page);
        }
        //调用定时任务跟新数据库和redis
        pageTask.task();
        Page<PagePostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        //如果类型为0则不传类型为综合
        if(pageQueryDto.getType()==0){
            pageQueryDto.setType(null);
        }
        Integer type = pageQueryDto.getType();
        // 查询到的该页数据
        List<PagePostVo> postVos;
        if (pageQueryDto.getSort()==1){
            postVos= postMapper.selectPostByConditions(page, pageQueryDto.getType(), pageQueryDto.getCondition(), pageQueryDto.getStartTime(), pageQueryDto.getEndTime());
        }else{
            //显示热门的帖子
            postVos= postMapper.selectPostsByConditions(page, pageQueryDto.getType(), pageQueryDto.getCondition(),pageQueryDto.getStartTime(), pageQueryDto.getEndTime());
        }
        for (PagePostVo postVo : postVos) {
            //添加评论数
            //获取评论数
            Integer commentCount = getCommentCountFromCache(postVo.getId());
            postVo.setCommentCount(commentCount);
            //查寻点赞数
            //判断是否收藏
            Boolean collect = this.isCollectFromCache(postVo.getId(), request);
            //查询收藏数
            Integer collectCount = this.getCollectCountFromCache(postVo.getId());
            //判断是否点赞
            Boolean like = this.isLike(postVo.getId(), request);
            postVo.setIsLike(like);
            postVo.setCollectCount(collectCount);
            postVo.setIsCollect(collect);
            //显示标签
            //显示标签
            List<String> tags = this.getPostTagsFromCache(postVo.getId());
            postVo.setPostTags(tags);
        }
        page.setRecords(postVos);
        //缓存分页查询的结果并设置过期时间为一秒钟
        redisUtil.setRedisObjectWithOutTime(cacheKey, page, Values.PAGE_TTL);
        return ResponseResult.GET_POST_SUCCESS.put(page);
    }
    /**
     * 对帖子进行点赞
     *
     * @param id
     */
    @Override
    public ResponseResult<?> like(Long id, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //判断是否点赞
        Boolean isLike = redisTemplate.opsForSet().isMember(Values.KEY_LIKED + id, userInfo.getId().toString());
        Post post = postMapper.selectPostById(id);
        //如果帖子为空则返回帖子为空
        if (post == null) {
            return ResponseResult.POST_ID_ISNULL;
        }
        //如果为点赞则点赞
        if (BooleanUtils.isFalse(isLike)) {
            //点赞数+1
            post.setLikeCount(post.getLikeCount() + 1);
            int row = postMapper.updateById(post);
            //如果点赞成功则将用户id放入redis的set集合
            if (row > 0) {
                redisTemplate.opsForSet().add(Values.KEY_LIKED + id, userInfo.getId().toString());
                return ResponseResult.POST_LIKE_SUCCESS;
            }
            return ResponseResult.POST_LIKE_FAIL;
        } else {
            //取消点赞，点赞数-1
            post.setLikeCount(post.getLikeCount() - 1);
            int row = postMapper.updateById(post);
            //如果取消点赞成功则将用户id从redis的set集合中删除
            if (row > 0) {
                redisTemplate.opsForSet().remove(Values.KEY_LIKED + id, userInfo.getId().toString());
                return ResponseResult.UN_LIKE_SUCCESS;
            }
            return ResponseResult.UN_LIKE_FAIL;
        }
//         String cacheKey = Values.KEY_LIKED + id + ":" + userUtil.getUserInfo(request).getId();
//        //如果缓存存在则删除
//        if (redisUtil.isExist(cacheKey)){
//           redisUtil.deleteRedis(cacheKey);
//        }
//        //如果缓存存在则删除
//        if(redisUtil.isExist(Values.LIKE_COUNT+id)){
//            redisUtil.deleteRedis(Values.LIKE_COUNT+id);
//        }
//        Post post = postMapper.selectPostById(id);
//        if (post==null){
//            return ResponseResult.POST_ID_ISNULL;
//        }
//        //判断是否点过赞
//        Integer flag = likeRecordMapper.getFlagByPostId(id, userInfo.getId());
//        //已点赞取消点赞
//        if (flag != null && flag == 0) {
//            Integer integer = likeRecordMapper.deleteByPostId(userInfo.getId(), id);
//            return integer > 0 ? ResponseResult.UN_LIKE_SUCCESS : ResponseResult.UN_LIKE_FAIL;
//        }
//        //未点赞点赞
//        if (flag != null && flag == 1) {
//            likeRecordMapper.addByPostId(userInfo.getId(), id);
//            Message message = new Message(userInfo.getId(), post.getUserId(), id, 1, null);
//            messageProducer.sendToUser(message,request);
//            return ResponseResult.POST_LIKE_SUCCESS;
//        } else {
//            //将点赞数据放到数据库中
//            LikeRecord likeRecord = new LikeRecord();
//            likeRecord.setUserId(userInfo.getId());
//            likeRecord.setPostId(id);
//            likeRecordMapper.insert(likeRecord);
//            Message message = new Message(userInfo.getId(), post.getUserId(), id, 1, null);
//            messageProducer.sendToUser(message,request);
//        }
    }
    /**
     * 删除单个帖子
     * @param id
     * @param request
     * @return
     */
    @Override
    public ResponseResult<?> deletePostById(Long id, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //得到post对象
        Post post = postMapper.selectPostById(id);
        if (post == null) {
            return ResponseResult.POST_ID_ISNULL;
        }
        //判断是否为帖子的发布者 如果不是发布者则给写帖人发送消息
        if (!post.getUserId().equals(userInfo.getId()) ) {
            Message message = new Message(userInfo.getId(), post.getUserId(), id,4, "管理员删除了您发布的博文");
            messageProducer.sendToUser(message,request);
        }
        //删除帖子的图片
        postImagesMapper.deleteImagesByPostId(id);
        //2.删除帖子对应的标签
        communityTagPostRelationsService.deleteByPostId(id);
        //进行软删除0为正常1为被删除
        post.setDeleteFlag(1);
        //保存到数据库
        int row = postMapper.updateById(post);
        //调用定时任务跟新数据库和redis
        pageTask.task();
        return row>0 ? ResponseResult.POST_DELETE_SUCCESS : ResponseResult.POST_DELETE_FAIL;
    }

    /**
     * 根据id集合查询帖子
     * @param pageQueryDto
     * @param request
     * @return
     */
    @Override
    public Page<PagePostVo> selectPostByIds(PageDto pageQueryDto, HttpServletRequest request) {
        Page<PagePostVo> page=new Page(pageQueryDto.getPage(),pageQueryDto.getPageSize());
        List<PagePostVo> postVos = postMapper.selectPostsByIds(page, pageQueryDto.getIds());
        for (PagePostVo postVo : postVos) {
            //添加评论数
            //添加评论数
            //获取评论数
            Integer commentCount = getCommentCountFromCache(postVo.getId());
            postVo.setCommentCount(commentCount);
            //判断是否收藏
            Boolean collect = this.isCollectFromCache(postVo.getId(), request);
            //查询收藏数
            Integer collectCount = this.getCollectCountFromCache(postVo.getId());
            //判断是否点赞
            Boolean like = isLike(postVo.getId(), request);
            postVo.setIsLike(like);
            postVo.setCollectCount(collectCount);
            postVo.setIsCollect(collect);
            //显示标签
            //显示标签
            List<String> tags = this.getPostTagsFromCache(postVo.getId());
            postVo.setPostTags(tags);
        }
        page.setRecords(postVos);
        return page;
    }

    /**
     * 判断是否点赞
     *
     * @param id
     * @param request
     * @return
     */
    public Boolean isLike(Long id, HttpServletRequest request) {
        //获取用户信息
        User userInfo = userUtil.getUserInfo(request);
        //判断用户是否点过赞
        Boolean isLike = redisTemplate.opsForSet().isMember(Values.KEY_LIKED + id, userInfo.getId().toString());
        return BooleanUtils.isTrue(isLike);
    }


    /**
     * 缓存标签信息
     *
     * @param postId
     * @return
     */
    private List<String> getPostTagsFromCache(Long postId) {
        String cacheKey = Values.POST_TAGS_KEY + postId;
        if (redisUtil.isExist(cacheKey)) {
            return (List<String>) redisUtil.getRedisObject(cacheKey, List.class);
        }
        List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(postId);
        List<String> tagNames = new ArrayList<>();
        for (Long tagId : tagIds) {
            String tagName = communityTagMapper.findById(tagId);
            tagNames.add(tagName);
        }
        redisUtil.setRedisObjectWithOutTime(cacheKey, tagNames, Values.OUT_TIME); // 缓存1小时
        return tagNames;
    }

    /**
     * 缓存评论数
     *
     * @param postId
     * @return
     */
    private Integer getCommentCountFromCache(Long postId) {
        String cacheKey = Values.COMMENT_COUNT_KEY + postId;
        if (redisUtil.isExist(cacheKey)) {
            return (Integer) redisUtil.getRedisObject(cacheKey, Integer.class);
        }
        //获取评论数
        //多级评论数
        Integer commentCount = postCommentAllMapper.selectCommentCount(postId);
        if (commentCount == null) {
            commentCount = 0;
        }
        //一级评论数
        Integer OneCount = commentOneMapper.selectCountByPostId(postId);
        if (OneCount == null) {
            OneCount = 0;
        }
        redisUtil.setRedisObjectWithOutTime(cacheKey, commentCount+OneCount, Values.OUT_TIME); // 缓存1小时
        return commentCount;
    }

//    /**
//     * 缓存点赞数
//     *
//     * @param postId
//     * @return
//     */
//
//    private Integer getLikeCountFromCache(Long postId) {
//        String cacheKey = Values.LIKE_COUNT + postId;
//        if (redisUtil.isExist(cacheKey)) {
//            return (Integer) redisUtil.getRedisObject(cacheKey, Integer.class);
//        }
//        Integer likeCount = likeRecordMapper.selectCountByPostId(postId);
//        if (likeCount == null) {
//            likeCount = 0;
//        }
//        redisUtil.setRedisObjectWithOutTime(cacheKey, likeCount, Values.OUT_TIME); // 缓存1小时
//        return likeCount;
//    }

    /**
     * 缓存收藏数
     *
     * @param postId
     * @return
     */
    private Integer getCollectCountFromCache(Long postId) {
        String cacheKey = Values.COLLECT_COUNT_KEY + postId;
        if (redisUtil.isExist(cacheKey)) {
            return (Integer) redisUtil.getRedisObject(cacheKey, Integer.class);
        }
        Integer collectCount = userCollectMapper.selectCountByPostId(postId);
        if (collectCount == null) {
            collectCount = 0;
        }
        redisUtil.setRedisObjectWithOutTime(cacheKey, collectCount, Values.OUT_TIME); // 缓存1小时
        return collectCount;
    }
//    /**
//     * 是否点赞
//     *
//     * @param postId
//     * @param request
//     * @return
//     */
//
//    private Boolean isLikeFromCache(Long postId, HttpServletRequest request) {
//        String cacheKey = Values.KEY_LIKED + postId + ":" + userUtil.getUserInfo(request).getId();
//        if (redisUtil.isExist(cacheKey)) {
//            return (Boolean) redisUtil.getRedisObject(cacheKey, Boolean.class);
//        }
//        Boolean isLike = this.isLike(postId, request);
//        redisUtil.setRedisObjectWithOutTime(cacheKey, isLike, Values.OUT_TIME); // 缓存1小时
//        return isLike;
//    }
    /**
     * 是否收藏
     *
     * @param postId
     * @param request
     * @return
     */
    private Boolean isCollectFromCache(Long postId, HttpServletRequest request) {
        String cacheKey = Values.IS_COLLECT__KEY + postId + ":" + userUtil.getUserInfo(request).getId();
        if (redisUtil.isExist(cacheKey)) {
            return (Boolean) redisUtil.getRedisObject(cacheKey, Boolean.class);
        }
        Boolean isCollect = userCollectService.isCollect(postId, request);
        redisUtil.setRedisObjectWithOutTime(cacheKey, isCollect, Values.OUT_TIME); // 缓存1小时
        return isCollect;
    }


}




