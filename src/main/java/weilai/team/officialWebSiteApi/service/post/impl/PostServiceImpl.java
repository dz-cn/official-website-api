package weilai.team.officialWebSiteApi.service.post.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.community.DO.CommunityTagPostRelations;
import weilai.team.officialWebSiteApi.entity.message.DO.Message;
import weilai.team.officialWebSiteApi.entity.post.DO.LikeRecord;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;

import weilai.team.officialWebSiteApi.entity.post.DO.PostImages;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageResult;
import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.entity.post.VO.PagePostVo;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;

import weilai.team.officialWebSiteApi.entity.post.VO.UserPostVo;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileDirEnum;
import weilai.team.officialWebSiteApi.entity.recruit.enums.FileTypeEnum;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagMapper;
import weilai.team.officialWebSiteApi.mapper.community.CommunityTagPostRelationsMapper;
import weilai.team.officialWebSiteApi.mapper.post.LikeRecordMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostImagesMapper;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.mapper.post.UserCollectMapper;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentAllMapper;
import weilai.team.officialWebSiteApi.mapper.postComment.PostCommentOneMapper;
import weilai.team.officialWebSiteApi.service.community.CommunityTagPostRelationsService;
import weilai.team.officialWebSiteApi.service.post.PostService;

import weilai.team.officialWebSiteApi.service.recruit.FileService;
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
    implements PostService{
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
    private CommunityTagPostRelationsService communityTagPostRelationsService;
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
    /**
     * 发布帖子
     * @param postDto
     *
     */
    @Transactional
    @Override
    public ResponseResult<?> put(PostDto postDto, HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        Post post = new Post();
        if (postDto.getPostAbstract().length()>100){
            //如果概要大于100个字，则截取前100个字作为概要
            postDto.setPostAbstract(postDto.getPostAbstract().substring(0,100));
        }
        else if (postDto.getPostAbstract().length()==0){
            //如果帖子的总字数小于100，则将帖子的总字数作为概要
            if (postDto.getPostTxt().length()<=100){
                postDto.setPostAbstract(postDto.getPostTxt());
            }
            else{
                //如果前端未传来帖子概要则取帖子的前100个字作为概要
                postDto.setPostAbstract(postDto.getPostTxt().substring(0, 100));
            }
        }
        //用BeanUtils 将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto,post);
        post.setPostTime(LocalDateTime.now());
        //获取用户id
        post.setUserId(userInfo.getId());
         int row = postMapper.insert(post);
        Long postId=post.getId();
        //添加图片
        List<MultipartFile> images = postDto.getImages();
        //如果图片数量大于9，返回图片数量超出限制
        if(images.size() >= 9){
            return ResponseResult.IMAGE_OUT_LIMIT;
        }
        for (MultipartFile image : images) {
            PostImages postImages = new PostImages();
            postImages.setPostId(postId);
            //如果文件类型不正确，返回文件类型错误
            if(!FileUtil.isExpectedFileType(image, FileTypeEnum.IMAGE))
            {
                continue;
            }
            String imageUrl = fileService.uploadFile(image, FileDirEnum.POST);
            postImages.setImageUrl(imageUrl);
            //保存到数据库
            postImagesMapper.insert(postImages);
        }
        //公告不添加标签
        if(postDto.getType()!=2){
            //添加标签
            String[] tags = postDto.getTags();
            communityTagPostRelationsService.addTagById(postId,tags);
        }
        return row>0?ResponseResult.POST_PUT_SUCCESS:ResponseResult.POST_PUT_FAIL;
    }
    /**
     * 软删除帖子
     * @param id
     */
    @Override
    public ResponseResult<?> deletePostById(Long id,HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //得到post对象
        Post post = postMapper.selectPostById(id);
        //如果查询不到该帖子则返回帖子id不存在
        if (post==null){
            return ResponseResult.POST_ID_ISNULL;
        }
        //如果发布者id和当前用户id不相等则返回删除失败
        if (!post.getId().equals(userInfo.getId())){
            return ResponseResult.POST_DELETE_FAIL;
        }
        //进行软删除0为正常1为被删除
        post.setDeleteFlag(1);
        //保存到数据库
        int row = postMapper.updateById(post);
        return row>0?ResponseResult.POST_DELETE_SUCCESS:ResponseResult.POST_DELETE_FAIL;
    }
    /**
     * 查看帖子的详细信息
     * @param id
     * @return
     *
     */
    @Override
    public ResponseResult<?> getOnePost(Long id,HttpServletRequest request) {
        //查看该帖子是否点赞
        Boolean like = this.isLike(id, request);
        //查看该帖子是否收藏
        Boolean collect = userCollectService.isCollect(id, request);
        PostVo postVo =null;
        boolean isExist = redisUtil.isExist(Values.KEY_POST_VO+id);
        //如果不存在就查询数据库
        if (!isExist){
            //储存到list中方便进行定时任务
           keyPostVoSet.add(Values.KEY_POST_VO+id);
            //获取一条帖子的详细信息
             postVo = postMapper.getById(id);
            //每访问一次访问量加1
             postVo.setViewCount(postVo.getViewCount()+1);
            //设置有效期为3天
            redisUtil.setRedisObjectWithOutTime(Values.KEY_POST_VO+id,postVo, Values.POST_OUT_TIME1);
        }else{
            //如果存在就直接从redis中获取数据
            postVo=(PostVo) redisUtil.getRedisObject(Values.KEY_POST_VO+id,PostVo.class);
            postVo.setViewCount(postVo.getViewCount()+1);
            redisUtil.setRedisObject(Values.KEY_POST_VO+id,postVo);
        }

         //添加图片
            List<String> images = postImagesMapper.getImagesByPostId(id);
            postVo.setPostImg(images);
            postVo.setIsLike(like);
            postVo.setIsCollect(collect);
            //显示标签
            List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(id);
            List<String> tagNames = new ArrayList<>();
           for (Long tagId : tagIds) {
               String tagName = communityTagMapper.findById(tagId);
               tagNames.add(tagName);
            }
           postVo.setPostTags(tagNames);
        //获取评论数
        //多级评论数
        Integer commentCount = postCommentAllMapper.selectCommentCount(id);
        if (commentCount==null){
            commentCount=0;
        }
        //一级评论数
        Integer OneCount = commentOneMapper.selectCountByPostId(id);
        if (OneCount==null){
            OneCount=0;
        }
        postVo.setCommentCount(OneCount+commentCount);
        //获取点赞量
        Integer likeCount = likeRecordMapper.selectCountByPostId(id);
        //获取收藏量
        Integer collectCount = userCollectMapper.selectCountByPostId(id);
        postVo.setCollectCount(collectCount);
        postVo.setLikeCount(likeCount);
        //将访问量添加到redis中
        redisUtil.setRedisObject(Values.KEY_VIEW_COUNT+id,postVo.getViewCount());
        keyViewCountSet.add(Values.KEY_VIEW_COUNT+id);
        //如果访问量大于等于10000则更新数据库
        Integer redisObject = redisUtil.getRedisObject(Values.KEY_VIEW_COUNT + id, Integer.class);
        if(redisObject%10000 ==0){
            postMapper.updateViewCountById(postVo.getViewCount(),id);
            //更新完数据库后删除redis中的数据
            redisUtil.deleteRedis(Values.KEY_VIEW_COUNT+id);
            redisUtil.deleteRedis(Values.KEY_POST_VO+id);
        }
        return ResponseResult.GET_POST_SUCCESS.put(postVo);
    }
    /**
     * 根据id修改帖子的信息
     * @param postDto
     *
     */
    @Override
    public ResponseResult<?> updatePostById(UpdatePostDto postDto,HttpServletRequest request) {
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
        postImagesMapper.deleteByPostId(postDto.getId());
        //再添加图片
        List<MultipartFile> images = postDto.getPostImages();
        //如果图片数量大于9，返回图片数量超出限制
        if (images.size() >= 9) {
            return ResponseResult.IMAGE_OUT_LIMIT;
        }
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
            //创建一个post对象
            Post post = new Post();
            //将postDto中的属性复制到post中
            BeanUtils.copyProperties(postDto, post);
            return postMapper.updateById(post) > 0 ? ResponseResult.UPDATE_SUCCESS : ResponseResult.UPDATE_FAIL;
    }
    /**
     * 分页条件查询帖子列表
     * @param pageQueryDto
     *
     */
    @Override
    public ResponseResult<?>  pageQuery(PageQueryDto pageQueryDto,HttpServletRequest request) {
        //当分页查询时更新数据库中保存的访问量
        this.keyViewCountSet.forEach(key -> {
            if (redisUtil.isExist(key)) {
                Integer viewCount = redisUtil.getRedisObject(key, Integer.class);
                Long id = Long.parseLong(key.split(":")[1]);
                postMapper.updateViewCountById(viewCount, id);
                redisUtil.deleteRedis(key);
            }
        });
        //将中保存的帖子对象删除
        this.keyPostVoSet.forEach(key -> {
            redisUtil.deleteRedis(key);
        });
        Page<PagePostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        // 查询到的该页数据
        List<PagePostVo> postVos = postMapper.selectUsersByConditions(page, pageQueryDto.getTitle(), pageQueryDto.getStartTime(), pageQueryDto.getEndTime());
        for (PagePostVo postVo : postVos) {
            //添加评论数
            //获取评论数
           //多级评论数
        Integer commentCount = postCommentAllMapper.selectCommentCount(postVo.getId());
        if (commentCount==null){
            commentCount=0;
        }
        //一级评论数
        Integer OneCount = commentOneMapper.selectCountByPostId(postVo.getId());
        if (OneCount==null){
            OneCount=0;
        }
            postVo.setCommentCount(OneCount + commentCount);
            //查寻点赞数
            Integer likeCount = likeRecordMapper.selectCountByPostId(postVo.getId());
            //判断是否收藏
            Boolean collect = userCollectService.isCollect(postVo.getId(), request);
            //查询收藏数
            Integer collectCount = userCollectMapper.selectCountByPostId(postVo.getId());
            //判断是否点赞
            postVo.setIsLike(this.isLike(postVo.getId(), request));
            postVo.setLikeCount(likeCount);
            postVo.setCollectCount(collectCount);
            postVo.setIsCollect(collect);
            //显示标签
            //显示标签
            List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(postVo.getId());
            List<String> tagNames = new ArrayList<>();
           for (Long tagId : tagIds) {
               String tagName = communityTagMapper.findById(tagId);
               tagNames.add(tagName);
            }
           postVo.setPostTags(tagNames);
        }
        //总条数PageResult<PostVo>
        long total = page.getTotal();
        return ResponseResult.GET_POST_SUCCESS.put(new PageResult<>(total, postVos));
    }
    /**
     * 对帖子进行点赞
     * @param id
     */
    @Override
    public ResponseResult<?> like(Long id,HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //判断是否点过赞
        Integer flag = likeRecordMapper.getFlagByPostId(id, userInfo.getId());
        //已点赞取消点赞
        if (flag != null&& flag==0){
            Integer integer = likeRecordMapper.deleteByPostId(userInfo.getId(), id);
            return integer>0?ResponseResult.UN_LIKE_SUCCESS:ResponseResult.UN_LIKE_FAIL;
        }
        //未点赞点赞
        if (flag != null&& flag==1){
             likeRecordMapper.addByPostId(userInfo.getId(),id);
            return ResponseResult.POST_LIKE_SUCCESS;
        }else {
            //将点赞数据放到数据库中
            LikeRecord likeRecord = new LikeRecord();
            likeRecord.setUserId(userInfo.getId());
            likeRecord.setPostId(id);
            likeRecordMapper.insert(likeRecord);
        }
        return ResponseResult.POST_LIKE_SUCCESS;
    }

    /**
     * 用户发布的帖子（博客/公告/交流/头脑风暴）列表
     * @param request
     * @return
     */
    @Override
    public ResponseResult<?> userPostList(Integer type,HttpServletRequest request) {

        //获取用户信息
        User userInfo = userUtil.getUserInfo(request);
        if(userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //当查询时更新数据库中保存的访问量
        this.keyViewCountSet.forEach(key -> {
            if (redisUtil.isExist(key)) {
                Integer viewCount = redisUtil.getRedisObject(key, Integer.class);
                Long id = Long.parseLong(key.split(":")[1]);
                postMapper.updateViewCountById(viewCount, id);
                redisUtil.deleteRedis(key);
            }
        });
        //将中保存的帖子对象删除
        this.keyPostVoSet.forEach(key -> {
            redisUtil.deleteRedis(key);
        });
        //获取自己发布的帖子
        List<UserPostVo> userPostVos = postMapper.selectUserPostList(userInfo.getId(),type);
        for (UserPostVo userPostVo : userPostVos) {
            userPostVo.setUserId(userInfo.getId());
            //添加评论数
            //获取评论数
           //多级评论数
        Integer commentCount = postCommentAllMapper.selectCommentCount(userPostVo.getId());
        if (commentCount==null){
            commentCount=0;
        }
        //一级评论数
        Integer OneCount = commentOneMapper.selectCountByPostId(userPostVo.getId());
        if (OneCount==null){
            OneCount=0;
        }
            userPostVo.setCommentCount(OneCount + commentCount);
            //查寻点赞数
            Integer likeCount = likeRecordMapper.selectCountByPostId(userPostVo.getId());
            //判断是否收藏
            Boolean collect = userCollectService.isCollect(userPostVo.getId(), request);
            //查询收藏数
            Integer collectCount = userCollectMapper.selectCountByPostId(userPostVo.getId());
            //判断是否点赞
            userPostVo.setIsLike(this.isLike(userPostVo.getId(), request));
            userPostVo.setLikeCount(likeCount);
            userPostVo.setCollectCount(collectCount);
            userPostVo.setIsCollect(collect);
            List<String> tagNames= new ArrayList<>();
            if(type!=2){
                //显示标签
                //显示标签
                List<Long> tagIds = communityTagPostRelationsMapper.findTagIds(userPostVo.getId());
                tagNames = new ArrayList<>();
                for (Long tagId : tagIds) {
                    String tagName = communityTagMapper.findById(tagId);
                    tagNames.add(tagName);
                }
            }
           userPostVo.setPostTags(tagNames);
        }
        return ResponseResult.GET_POST_SUCCESS.put(userPostVos);
    }

    /**
     * 判断是否点赞
     * @param id
     * @param request
     * @return
     */
    public Boolean isLike(Long id,HttpServletRequest request){
         User userInfo = userUtil.getUserInfo(request);
        Integer flag = likeRecordMapper.getFlagByPostId(id, userInfo.getId());
        //未点赞
        if (flag!=null&&flag==1){
            return false;
        }
        //已点赞
        if(flag!=null&&flag==0){
            return true;
        }else{
            //未点赞
            return false;
        }
    }
}




