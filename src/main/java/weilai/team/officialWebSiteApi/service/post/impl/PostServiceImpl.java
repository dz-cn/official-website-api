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
    public ResponseResult<?> deletePostById(Long id) {
        //得到post对象
        Post post = postMapper.selectPostById(id);
        //如果查询不到该帖子则返回帖子id不存在
        if (post==null){
            return ResponseResult.POST_ID_ISNULL;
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
        boolean exist = redisUtil.isExist("post" + id);
        //如果不存在就查询数据库
        if (!exist){
            //获取一条帖子的详细信息
             postVo = postMapper.getById(id);
             //每访问一次访问量加1
             postVo.setViewCount(postVo.getViewCount()+1);

            //设置有效期为3天
            redisUtil.setRedisObjectWithOutTime("post"+id,postVo,60*60*24*1000*3L);
        }else{
            //如果存在就直接从redis中获取数据
            postVo=(PostVo) redisUtil.getRedisObject("post"+id,PostVo.class);
            postVo.setViewCount(postVo.getViewCount()+1);
            //设置有效期为3天
            redisUtil.setRedisObjectWithOutTime("post"+id,postVo,60*60*24*1000*3L);
        }
        //将访问量添加到redis中
        redisUtil.setRedisObject("ViewCount"+id,postVo.getViewCount());
        //如果访问量大于等于10000则更新数据库
        if(redisUtil.getRedisObject("ViewCount"+id,Integer.class)>=10000){
            postMapper.updateViewCountById(postVo.getViewCount(),id);
        }
        //如果查询不到该帖子则返回帖子不存在
        if (postVo==null){
            return ResponseResult.POST_ID_ISNULL;
        }
        return ResponseResult.GET_POST_SUCCESS.put(postVo);
    }
    /**
     * 根据id修改帖子的信息
     * @param postDto
     */
    @Override
    public ResponseResult<?> updatePostById(UpdatePostDto postDto) {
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
    public ResponseResult<?> like(Long id) {
        //是否存在该键值对
        boolean exist = redisUtil.isExist("postLike:" + id);
        //如果不存在该键值对则查询数据库找到点赞数并加1
        if (!exist){
           Post post=postMapper.selectPostById(id);
           //如果查询不到该帖子则返回帖子不存在
           if (post==null){
               return ResponseResult.POST_ID_ISNULL;
           }
            redisUtil.setRedisObject("postLike:"+id,post.getLikeCount()+1);
        }else{
            //如果存在该键值对则获取点赞数
            Integer likeCount = (Integer) redisUtil.getRedisObject("postLike:"+id,Integer.class);
            //点赞数加一
            likeCount++;
            redisUtil.setRedisObject("postLike:"+id,likeCount);
        }
        //如果点赞数大于10000则将点赞数保存到数据库中
        if(redisUtil.getRedisObject("postLike:"+id,Integer.class)>=10000){
          int likeCount =  redisUtil.getRedisObject("postLike:"+id,Integer.class);
            postMapper.updateLikeCountById(likeCount,id);
        }
        return ResponseResult.POST_LIKE_SUCCESS;
    }
    /**
     * 取消点赞
     * @param id
     * @return
     */
    @Override
    public ResponseResult<?> unLike(Long id) {
        //记录取消删除的个数
        int count =0;
        boolean exist = redisUtil.isExist("postLike:" + id);
        if (!exist){
            //如果没有该键值对则查询数据库找到点赞数并减一
            Post post = postMapper.selectPostById(id);
            //如果查询不到该帖子则返回帖子不存在
            if (post==null){
                return ResponseResult.POST_ID_ISNULL;
            }
            redisUtil.setRedisObject("postLike:"+id,post.getLikeCount()-1);
            count++;
        }
        //如果存在该键值对则获取点赞数并减一
        Integer likeCount = (Integer) redisUtil.getRedisObject("postLike:"+id,Integer.class);
        likeCount--;
        count++;
        redisUtil.setRedisObject("postLike:"+id,likeCount);
        //如果取消点赞数大于等于10000则更改数据库中的点赞数
        if (count>=10000){
            postMapper.updateLikeCountById(likeCount,id);
        }
        return ResponseResult.UN_LIKE_SUCCESS;
    }
}




