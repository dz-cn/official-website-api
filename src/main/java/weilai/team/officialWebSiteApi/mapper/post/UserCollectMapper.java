package weilai.team.officialWebSiteApi.mapper.post;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import weilai.team.officialWebSiteApi.util.ResponseResult;

import java.util.ArrayList;
import java.util.List;

/**
* @author 35543
* @description 针对表【user_collect(用户的收藏[贴子])】的数据库操作Mapper
* @createDate 2024-11-13 16:30:33
* @Entity weilai.team.officialWebSiteApi.entity.post.DO.UserCollect
*/
@Mapper
public interface UserCollectMapper extends BaseMapper<UserCollect> {

    /**
     * 查询所有的收藏帖子的id
     * @return
     */
    List<Long> selectAllIds();

    /**
     * 软删除收藏
     * @param userId
     * @param id
     * @return
     */
    @Update("update user_collect set delete_flag=1 where collect_post=#{id} and user_id=#{userId}")
    boolean deleteByPostId(Long userId,Long id);

    /**
     * 修改删除状态达到收藏的目的
     * @param id
     *
     * @return
     */
    @Update("update user_collect set delete_flag=0 where collect_post=#{id}")
    boolean addCollect(Long id);

    /**
     * 查询收藏状态
     * @param id
     * @return
     */
    @Select("select delete_flag from user_collect where collect_post=#{id}")
    Integer selectByPostId(Long id);

}




