package weilai.team.officialWebSiteApi.service.post.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.post.DO.LikeRecord;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;

import weilai.team.officialWebSiteApi.entity.post.DO.PostImages;
import weilai.team.officialWebSiteApi.entity.post.DTO.AdminPageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;

import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.entity.post.VO.AdminPostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PagePostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;

import weilai.team.officialWebSiteApi.entity.post.VO.UserPostVo;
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

import java.time.LocalDateTime;

import java.util.ArrayList;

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
    private LikeRecordMapper likeRecordMapper;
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
    ;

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
        if (postDto.getType() == 2) {
            // TODO:公告操作
        }
        Post post = new Post();
        if (postDto.getPostAbstract().length() > 100) {
            //如果概要大于100个字，则截取前100个字作为概要
            postDto.setPostAbstract(postDto.getPostAbstract().substring(0, 100));
        } else if (postDto.getPostAbstract().length() == 0) {
            //如果帖子的总字数小于100，则将帖子的总字数作为概要
            if (postDto.getPostTxt().length() <= 100) {
                postDto.setPostAbstract(postDto.getPostTxt());
            } else {
                //如果前端未传来帖子概要则取帖子的前100个字作为概要
                postDto.setPostAbstract(postDto.getPostTxt().substring(0, 100));
            }
        }
        //用BeanUtils 将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto, post);
        post.setPostTime(LocalDateTime.now());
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
        //公告不添加标签
        if (postDto.getType() != 2) {
            //添加标签
            String[] tags = postDto.getTags();
            communityTagPostRelationsService.addTagById(postId, tags);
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
        Boolean isLike = this.isLikeFromCache(id, request);
        //查寻点赞数
        Integer likeCount = this.getLikeCountFromCache(id);
        //判断是否收藏
        Boolean isCollect = this.isCollectFromCache(id, request);
        //查询收藏数
        Integer collectCount = this.getCollectCountFromCache(id);
        postVo.setIsLike(isLike);
        postVo.setIsCollect(isCollect);
        postVo.setCollectCount(collectCount);
        postVo.setLikeCount(likeCount);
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
        String[] tags = postTags.toArray(new String[0]);
        communityTagPostRelationsService.addTagById(postDto.getId(), tags);
        //创建一个post对象
        Post post = new Post();
        //将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto, post);
        return postMapper.updateById(post) > 0 ? ResponseResult.UPDATE_SUCCESS : ResponseResult.UPDATE_FAIL;
    }

    /**
     * 分页条件查询帖子列表
     *
     * @param pageQueryDto
     */
    @Override
    public ResponseResult<?> pageQuery(PageQueryDto pageQueryDto, HttpServletRequest request) {
       //缓存分页查询的结果
        String cacheKey = Values.PAGE_KEY + pageQueryDto.getPage() + ":" + pageQueryDto.getPageSize() + ":" + pageQueryDto.getTitle() + ":" + pageQueryDto.getStartTime() + ":" + pageQueryDto.getEndTime() + ":" + pageQueryDto.getType();
        if (redisUtil.isExist(cacheKey)) {
        Page page =  redisUtil.getRedisObject(cacheKey, Page.class);
        return ResponseResult.GET_POST_SUCCESS.put(page);
    }
        //调用定时任务跟新数据库和redis
        pageTask.task();
        //如果页码为空则默认为第一页
        if (pageQueryDto.getPage() == null) {
            pageQueryDto.setPage(1);
        }
        //如果每页条数为空则默认为5条
        if (pageQueryDto.getPageSize() == null) {
            pageQueryDto.setPageSize(15);
        }
        //如果类型为空则默认为帖子
        if (pageQueryDto.getType() == null){
            pageQueryDto.setType(1);
        }
        Page<PagePostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        // 查询到的该页数据
        List<PagePostVo> postVos = postMapper.selectUsersByConditions(page, pageQueryDto.getTitle(), pageQueryDto.getStartTime(), pageQueryDto.getEndTime(), pageQueryDto.getType());
        for (PagePostVo postVo : postVos) {
            //添加用户信息
            Long userId = postVo.getUserId();
            //获取发布帖子的用户信息
            User user = userMapper.selectById(userId);
            //添加用户头像和昵称
            postVo.setHeadPortrait(user.getHeadPortrait());
            postVo.setName(user.getName());
            //添加评论数
            //获取评论数
           Integer commentCount = getCommentCountFromCache(postVo.getId());
            postVo.setCommentCount(commentCount);
            //查寻点赞数
            Integer likeCount = this.getLikeCountFromCache(postVo.getId());
            //判断是否收藏
            Boolean collect = this.isCollectFromCache(postVo.getId(), request);
            //查询收藏数
            Integer collectCount = this.getCollectCountFromCache(postVo.getId());
            //判断是否点赞
            Boolean like = this.isLikeFromCache(postVo.getId(), request);
            postVo.setIsLike(like);
            postVo.setLikeCount(likeCount);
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
         String cacheKey = Values.KEY_LIKED + id + ":" + userUtil.getUserInfo(request).getId();
        //如果缓存存在则删除
        if (redisUtil.isExist(cacheKey)){
           redisUtil.deleteRedis(cacheKey);
        }
        //如果缓存存在则删除
        if(redisUtil.isExist(Values.LIKE_COUNT+id)){
            redisUtil.deleteRedis(Values.LIKE_COUNT+id);
        }
        Post post = postMapper.selectPostById(id);
        //判断是否点过赞
        Integer flag = likeRecordMapper.getFlagByPostId(id, userInfo.getId());
        //已点赞取消点赞
        if (flag != null && flag == 0) {
            Integer integer = likeRecordMapper.deleteByPostId(userInfo.getId(), id);
            return integer > 0 ? ResponseResult.UN_LIKE_SUCCESS : ResponseResult.UN_LIKE_FAIL;
        }
        //未点赞点赞
        if (flag != null && flag == 1) {
            likeRecordMapper.addByPostId(userInfo.getId(), id);
            Message message = new Message(userInfo.getId(), post.getUserId(), id, 1, null);
            messageProducer.sendToUser(message,request);
            return ResponseResult.POST_LIKE_SUCCESS;
        } else {
            //将点赞数据放到数据库中
            LikeRecord likeRecord = new LikeRecord();
            likeRecord.setUserId(userInfo.getId());
            likeRecord.setPostId(id);
            likeRecordMapper.insert(likeRecord);
            Message message = new Message(userInfo.getId(), post.getUserId(), id, 1, null);
            messageProducer.sendToUser(message,request);
        }
        return ResponseResult.POST_LIKE_SUCCESS;
    }

    /**
     * 用户发布的帖子（博客/公告/交流/头脑风暴）列表
     *
     * @param request
     * @return
     */
    @Override
    public ResponseResult<?> userPostList(PageQueryDto pageQueryDto, HttpServletRequest request) {
        //缓存分页内容
        String cacheKey = Values.USER_POST_LIST_KEY + pageQueryDto.getPage() + ":" + pageQueryDto.getPageSize() + ":" + pageQueryDto.getTitle() + ":" + pageQueryDto.getStartTime() + ":" + pageQueryDto.getEndTime() + ":" + pageQueryDto.getType();
        if (redisUtil.isExist(cacheKey)) {
        Page page =  redisUtil.getRedisObject(cacheKey, Page.class);
        return ResponseResult.GET_POST_SUCCESS.put(page);
    }
        //如果页码为空则默认为第一页
        if (pageQueryDto.getPage() == null) {
            pageQueryDto.setPage(1);
        }
        //如果每页条数为空则默认为15条
        if (pageQueryDto.getPageSize() == null) {
            pageQueryDto.setPageSize(15);
        }
        //如果类型为空则默认为帖子
        if (pageQueryDto.getType() == null){
            pageQueryDto.setType(1);
        }
          Page<UserPostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        //获取用户信息
        User userInfo = userUtil.getUserInfo(request);
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //调用定时任务跟新数据库和redis
        pageTask.task();
        //获取自己发布的帖子
        List<UserPostVo> userPostVos = postMapper.selectUserPostList(page, userInfo.getId(), pageQueryDto.getTitle(), pageQueryDto.getStartTime(), pageQueryDto.getEndTime(), pageQueryDto.getType());
        for (UserPostVo userPostVo : userPostVos) {
            //添加用户头像和昵称
            userPostVo.setUserId(userInfo.getId());
            userPostVo.setHeadPortrait(userInfo.getHeadPortrait());
            userPostVo.setName(userInfo.getName());
            //添加总条数
            userPostVo.setTotal(userPostVos.size());
            //添加评论数
            //获取评论数
            //多级评论数
            Integer commentCount = getCommentCountFromCache(userPostVo.getId());
            userPostVo.setCommentCount(commentCount);
            //查寻点赞数
            Integer likeCount = this.getLikeCountFromCache(userPostVo.getId());
            //判断是否收藏
            Boolean collect = this.isCollectFromCache(userPostVo.getId(), request);
            //查询收藏数
            Integer collectCount = this.getCollectCountFromCache(userPostVo.getId());
            //判断是否点赞
            Boolean like = this.isLikeFromCache(userPostVo.getId(), request);
            userPostVo.setIsLike(like);
            userPostVo.setLikeCount(likeCount);
            userPostVo.setCollectCount(collectCount);
            userPostVo.setIsCollect(collect);
            List<String> tagNames = new ArrayList<>();
            if (pageQueryDto.getType() != 2) {
                //获取帖子标签
              tagNames=this.getPostTagsFromCache(userPostVo.getId());
            }
            userPostVo.setPostTags(tagNames);
        }
        page.setRecords(userPostVos);
        //过期时间为五秒钟为了尽可能确保一致性
        redisUtil.setRedisObjectWithOutTime(cacheKey, page, Values.PAGE_TTL);
        return ResponseResult.GET_POST_SUCCESS.put(page);
    }
    /**
     * 获取后台帖子列表
     *
     * @param request
     * @param pageQueryDto
     * @return
     */
    @Override
    public ResponseResult<?> adminPostList(AdminPageQueryDto pageQueryDto,HttpServletRequest request) {
     //缓存分页内容
      String cacheKey = Values.ADMIN_POST_LIST_KEY + pageQueryDto.getPage() + ":" + pageQueryDto.getPageSize() + ":" + pageQueryDto.getTitle() + ":" + pageQueryDto.getStartTime() + ":" + pageQueryDto.getEndTime() + ":" + pageQueryDto.getType()+":"+pageQueryDto.getName();
     if(redisUtil.isExist(cacheKey)){
         Page page= redisUtil.getRedisObject(cacheKey,Page.class);
         return ResponseResult.GET_POST_SUCCESS.put(page);
     }
       //如果页码为空则默认为第一页
        if (pageQueryDto.getPage() == null) {
            pageQueryDto.setPage(1);
        }
        //如果每页条数为空则默认为15条
        if (pageQueryDto.getPageSize() == null) {
            pageQueryDto.setPageSize(15);
        }
          Page<AdminPostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        //获取用户信息
        User userInfo = userUtil.getUserInfo(request);
        if (userInfo == null) {
            return ResponseResult.Unauthorized;
        }
        //调用定时任务跟新数据库和redis
        pageTask.task();
        List<AdminPostVo>adminPostVos= postMapper.selectAdminPostList(page,pageQueryDto.getTitle(),pageQueryDto.getStartTime(),pageQueryDto.getEndTime(),pageQueryDto.getType(),pageQueryDto.getName());
        page.setRecords(adminPostVos);
        //过期时间为一秒钟为了尽可能确保一致性
        redisUtil.setRedisObjectWithOutTime(cacheKey,page,Values.PAGE_TTL);
        return ResponseResult.GET_POST_SUCCESS.put(page);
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
     * 判断是否点赞
     *
     * @param id
     * @param request
     * @return
     */
    public Boolean isLike(Long id, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        Integer flag = likeRecordMapper.getFlagByPostId(id, userInfo.getId());
        //未点赞
        if (flag != null && flag == 1) {
            return false;
        }
        //已点赞
        if (flag != null && flag == 0) {
            return true;
        } else {
            //未点赞
            return false;
        }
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

    /**
     * 缓存点赞数
     *
     * @param postId
     * @return
     */

    private Integer getLikeCountFromCache(Long postId) {
        String cacheKey = Values.LIKE_COUNT + postId;
        if (redisUtil.isExist(cacheKey)) {
            return (Integer) redisUtil.getRedisObject(cacheKey, Integer.class);
        }
        Integer likeCount = likeRecordMapper.selectCountByPostId(postId);
        if (likeCount == null) {
            likeCount = 0;
        }
        redisUtil.setRedisObjectWithOutTime(cacheKey, likeCount, Values.OUT_TIME); // 缓存1小时
        return likeCount;
    }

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

    /**
     * 是否点赞
     *
     * @param postId
     * @param request
     * @return
     */

    private Boolean isLikeFromCache(Long postId, HttpServletRequest request) {
        String cacheKey = Values.KEY_LIKED + postId + ":" + userUtil.getUserInfo(request).getId();
        if (redisUtil.isExist(cacheKey)) {
            return (Boolean) redisUtil.getRedisObject(cacheKey, Boolean.class);
        }
        Boolean isLike = this.isLike(postId, request);
        redisUtil.setRedisObjectWithOutTime(cacheKey, isLike, Values.OUT_TIME); // 缓存1小时
        return isLike;
    }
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




