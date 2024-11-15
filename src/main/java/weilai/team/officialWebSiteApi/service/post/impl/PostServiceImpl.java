package weilai.team.officialWebSiteApi.service.post.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import weilai.team.officialWebSiteApi.entity.admin.DO.User;
import weilai.team.officialWebSiteApi.entity.post.DO.Post;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageQueryDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.PageResult;
import weilai.team.officialWebSiteApi.entity.post.DTO.PostDto;
import weilai.team.officialWebSiteApi.entity.post.DTO.UpdatePostDto;
import weilai.team.officialWebSiteApi.entity.post.VO.PostVo;
import weilai.team.officialWebSiteApi.mapper.post.PostMapper;
import weilai.team.officialWebSiteApi.service.post.PostService;
import weilai.team.officialWebSiteApi.util.RedisUtil;
import weilai.team.officialWebSiteApi.util.ResponseResult;
import weilai.team.officialWebSiteApi.util.UserUtil;
import weilai.team.officialWebSiteApi.util.Values;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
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
    /**
     * 发布帖子
     * @param postDto
     */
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
     */
    @Override
    public ResponseResult<?> getOnePost(Long id) {
        PostVo postVo =null;
        boolean isExist = redisUtil.isExist(Values.KEY_POST_VO+id);
        //如果不存在就查询数据库
        if (!isExist){
            //获取一条帖子的详细信息
             postVo = postMapper.getById(id);
             
             //每访问一次访问量加1
             postVo.setViewCount(postVo.getViewCount()+1);
             //如果redis缓存中又点赞的数据则取redis中的数据代替原点赞量
             if (redisUtil.isExist(Values.KEY_POST_LIKE+id)){
                 Integer likeCount = redisUtil.getRedisObject(Values.KEY_POST_LIKE+id,Integer.class);
                 postVo.setLikeCount(likeCount);
             }
            //设置有效期为3天
            redisUtil.setRedisObjectWithOutTime(Values.KEY_POST_VO+id,postVo, Values.POST_OUT_TIME1);
        }else{
            //如果存在就直接从redis中获取数据
            postVo=(PostVo) redisUtil.getRedisObject(Values.KEY_POST_VO+id,PostVo.class);
            postVo.setViewCount(postVo.getViewCount()+1);
            redisUtil.setRedisObject(Values.KEY_POST_VO+id,postVo);
        }
        //将访问量添加到redis中
        redisUtil.setRedisObject(Values.KEY_VIEW_COUNT+id,postVo.getViewCount());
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
     */
    @Override
    public ResponseResult<?> updatePostById(UpdatePostDto postDto,HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //查询是否为发布者如果不是则返回修改失败
        Post post1 = postMapper.selectPostById(postDto.getId());
        if(!post1.getUserId().equals(userInfo.getId())){
            return ResponseResult.UPDATE_FAIL;
        }
        //创建一个post对象
        Post post = new Post();
        //将postDto中的属性复制到post中
        BeanUtils.copyProperties(postDto,post);
        return postMapper.updateById(post)>0?ResponseResult.UPDATE_SUCCESS:ResponseResult.UPDATE_FAIL;
    }
    /**
     * 分页条件查询帖子
     * @param pageQueryDto
     */
    @Override
    public ResponseResult<?>  pageQuery(PageQueryDto pageQueryDto) {
        Page<PostVo> page = new Page<>(pageQueryDto.getPage(), pageQueryDto.getPageSize());
        // 查询到的该页数据
        List<PostVo> postVos = postMapper.selectUsersByConditions(page,pageQueryDto.getTitle(),pageQueryDto.getStartTime(),pageQueryDto.getEndTime());
        //总条数PageResult<PostVo>
        long total = page.getTotal();
        return ResponseResult.GET_POST_SUCCESS.put(new PageResult<>(total,postVos));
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
        if (redisUtil.isExist(Values.KEY_LIKED+userInfo.getId())){
            //如果存在该键值对则返回您已经点赞
            return ResponseResult.LIKED_COLLECTION;
        }else{
            //设置该键值对一分半钟后过期
            redisUtil.setRedisObjectWithOutTime(Values.KEY_LIKED+userInfo.getId(),Values.KEY_LIKED,Values.POST_OUT_TIME2);
        }
        //是否存在该键值对
        boolean exist = redisUtil.isExist(Values.KEY_POST_LIKE + id);
        //如果不存在该键值对则查询数据库找到点赞数并加1
        if (!exist){
           Post post =postMapper.selectPostById(id);
           //如果查询不到该帖子则返回帖子不存在
           if (post==null){
               return ResponseResult.POST_ID_ISNULL;
           }
            redisUtil.setRedisObject(Values.KEY_POST_LIKE+id,post.getLikeCount()+1);
        }else{
            //如果存在该键值对则获取点赞数
            Integer likeCount = (Integer) redisUtil.getRedisObject(Values.KEY_POST_LIKE+id,Integer.class);
            //点赞数加一
            likeCount++;
            redisUtil.setRedisObject(Values.KEY_POST_LIKE+id,likeCount);
        }
        //如果点赞数大于10000则将点赞数保存到数据库中
        int likeCount =  redisUtil.getRedisObject(Values.KEY_POST_LIKE+id,Integer.class);
        if(likeCount%10000==0){
          //更新数据库并删除redis
            postMapper.updateLikeCountById(likeCount,id);
            redisUtil.deleteRedis(Values.KEY_POST_LIKE+id);
        }
        return ResponseResult.POST_LIKE_SUCCESS;
    }
    /**
     * 取消点赞
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> unLike(Long id,HttpServletRequest request) {
        User userInfo = userUtil.getUserInfo(request);
        //如果用户为空则返回未登录
        if (userInfo==null){
            return ResponseResult.Unauthorized;
        }
        //查询是否为发布者如果不是则返回取消点赞失败
        Post post1 = postMapper.selectPostById(id);
        if(!post1.getUserId().equals(userInfo.getId())){
            return ResponseResult.UN_LIKE_FAIL;
        }
        boolean exist = redisUtil.isExist(Values.KEY_POST_LIKE + id);
        boolean isExist = redisUtil.isExist(Values.KEY_CANCELED+id);
        if (!exist||!isExist){
            //如果没有该键值对则查询数据库找到点赞数并减一
            Post post = postMapper.selectPostById(id);
            //如果查询不到该帖子则返回帖子不存在
            if (post==null){
                return ResponseResult.POST_ID_ISNULL;
            }
            redisUtil.setRedisObject(Values.KEY_POST_LIKE+id,post.getLikeCount()-1);
            redisUtil.setRedisObject(Values.KEY_CANCELED+id,1);
        }
        //如果存在该键值对则获取点赞数并减一
        Integer likeCount = (Integer) redisUtil.getRedisObject(Values.KEY_POST_LIKE+id,Integer.class);
        likeCount--;
        Integer redisObject = redisUtil.getRedisObject(Values.KEY_CANCELED + id, Integer.class);
        redisObject++;
        redisUtil.setRedisObject(Values.KEY_CANCELED+id,redisObject);
        redisUtil.setRedisObject(Values.KEY_POST_LIKE+id,likeCount);
        //如果取消点赞数大于等于10000则更改数据库中的点赞数并清除redis
        if (redisObject>=10000){
            postMapper.updateLikeCountById(likeCount,id);
            redisUtil.deleteRedis(Values.KEY_POST_LIKE+id);
            redisUtil.deleteRedis(Values.KEY_CANCELED+id);
        }
        return ResponseResult.UN_LIKE_SUCCESS;
    }
}




