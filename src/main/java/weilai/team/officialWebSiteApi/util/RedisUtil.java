package weilai.team.officialWebSiteApi.util;

import com.alibaba.fastjson2.JSON;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;
import weilai.team.officialWebSiteApi.entity.message.DTO.MessageNoticeDTO;
import weilai.team.officialWebSiteApi.entity.message.VO.MessageNoticeVO;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static weilai.team.officialWebSiteApi.util.Values.REDIS_NOTICE_USER_PREFIX;

@Component  //将 RedisUtil 类交给 IOC 容器管理，这样再使用是，就可以不用 new 而是注入的方式使用
public class RedisUtil {
    @Resource  // 注入 StringRedisTemplate 类
    private StringRedisTemplate redis;

    @Resource
    UserUtil userUtil;

    /**
     * 储存 String 类型的数据
     * @param key 键
     * @param value String 类型的值
     * @return true 储存成功
     */
    public boolean setRedisString(String key,String value){
        ValueOperations<String, String> str = redis.opsForValue();
        str.set(key,value);
        return true;
    }

    /**
     * 储存 String 类型的值，并设置有效时间
     * @param key 键
     * @param value String 类型的值
     * @param outTime 有效时间（毫秒）
     */
    public boolean setRedisStringWithOutTime (String key,String value,long outTime){
        ValueOperations<String, String> str = redis.opsForValue();
        str.set(key,value, Duration.ofMillis(outTime));
        return true;
    }

    /**
     * 通过键获取 String 类型的值
     * @param key 键
     * @return 该 String 类型的值
     */
    public String getRedisString (String key){
        ValueOperations<String, String> str = redis.opsForValue();
        return str.get(key);
    }

    /**
     * 储存 Object 类型的值。
     * 注意：如果是自定义类，则该类的所有属性的值
     *      不能为 null否则不能被序列化！
     * @param key 键
     * @param obj 值
     */
    public boolean setRedisObject (String key,Object obj){
        ValueOperations<String, String> str = redis.opsForValue();
        String jsonString = JSON.toJSONString(obj);
        str.set(key,jsonString);
        return true;
    }

    /**
     * 储存 Object 类型的值。
     * 注意：如果是自定义类，则该类的所有属性的值
     *      不能为 null否则不能被序列化！
     * @param key 键
     * @param obj 值
     * @param outTime 有效时间（毫秒）
     * @return true 储存成功
     */
    public boolean setRedisObjectWithOutTime (String key,Object obj,long outTime){
        ValueOperations<String, String> str = redis.opsForValue();
        String jsonString = JSON.toJSONString(obj);
        str.set(key,jsonString,Duration.ofMillis(outTime));
        return true;
    }

    /**
     * 通过键获取指定对象类型的值
     * @param key 键
     * @param clazz 指定对象的 <class>
     * @return 返回指定 <class> 的对象
     * @param <K> 表示泛型，用于指定任意类型的对象
     */
    public <K> K getRedisObject(String key,Class<K> clazz){
        ValueOperations<String, String> str = redis.opsForValue();
        String jsonString = str.get(key);
        return JSON.parseObject(jsonString,clazz);
    }

    /**
     * 根据键判断是否存在该值
     * @param key 键
     * @return true 存在
     *         false 不存在
     */
    public boolean isExist(String key){
        return getRedisString(key) != null;
    }

    /**
     * 删除指定键值对
     * @param key 键
     * @return true 删除成功
     *         false 删除失败
     */
    public boolean deleteRedis(String key){
        return Boolean.TRUE.equals(redis.delete(key));
    }

    /**
     * 在指定set集合中添加元素
     * @param ZSetName 表名
     * @param obj 值
     * @param outTime 有效时间（毫秒）
     * @return true 储存成功
     */
    public boolean setRedisZSetWithOutTime(String ZSetName,Long id, Object obj, long outTime) {
        // 获取 Redis 的 Sorted Set 操作接口
        ZSetOperations<String, String> zSetOps = redis.opsForZSet();

        // 将对象转换为 JSON 字符串
        String jsonString = JSON.toJSONString(obj);

        // 获取当前时间戳，作为排序的分数
        // 将对象添加到 Redis Sorted Set 中，使用时间戳作为分数
        zSetOps.add(ZSetName, jsonString, id);

        // 设置集合的过期时间
        redis.expire(ZSetName, Duration.ofMillis(outTime));

        return true;
    }


    /**
     * 分页获取redis中的数据
     * @param <T> 泛型类型参数，指定返回对象的类型
     * @param ZSetName Redis中Sorted Set的名称
     * @param page 页数
     * @param size 每页的数量
     * @param clazz 要反序列化的目标类的Class对象
     * @return 泛型列表
     */
    public <T> List<T> getMessageFromRedis(String ZSetName, int page, int size, Class<T> clazz) {
        // 获取 Redis 的 Sorted Set 操作接口
        ZSetOperations<String, String> zSetOps = redis.opsForZSet();

        // 计算 Redis 中分页的起始和结束位置
        long start = (page - 1) * size;  // 计算开始位置
        long end = Math.min(start + size - 1, zSetOps.zCard(ZSetName) - 1); // 确保结束位置不超过集合大小

        // 获取指定 setName 的数据，按时间戳排序（假设是降序），获取指定范围的数据
        Set<String> dataSet = zSetOps.reverseRange(ZSetName, start, end);

        List<T> resultList = new ArrayList<>();

        if (dataSet != null) {
            // 遍历 Redis 中的所有数据
            for (String jsonString : dataSet) {
                // 将 JSON 字符串反序列化为指定类型的对象
                T object = JSON.parseObject(jsonString, clazz);
                resultList.add(object);
            }
        }

        return resultList;
    }

    public List<MessageNoticeVO> getNoticeFromRedis(String ZSetName, int page, int size, HttpServletRequest request) {
        // 获取 Redis 的 Sorted Set 操作接口
        ZSetOperations<String, String> zSetOps = redis.opsForZSet();

        // 计算 Redis 中分页的起始和结束位置
        int start = (page - 1) * size;  // 计算开始位置
        int end = start + size - 1;     // 计算结束位置


        // 获取指定 setName 的所有数据，按时间戳排序，获取最新的 15 条数据
        Set<String> dataSet = zSetOps.reverseRange(ZSetName, start, end);  // 获取最新的 15 条数据

        List<MessageNoticeVO> messageNoticeVOS = new ArrayList<>();

        if (dataSet != null) {
            MessageNoticeVO messageNoticeVO;
            // 遍历 Redis 中的所有数据
            for (String jsonString : dataSet) {
                // 将 JSON 字符串反序列化为 MessageDTO 对象
                MessageNoticeDTO messageNoticeDTO = JSON.parseObject(jsonString, MessageNoticeDTO.class);
                String name=REDIS_NOTICE_USER_PREFIX+messageNoticeDTO.getNoticeId();
                if(isReadNotice(name, userUtil.getUserInfo(request).getId())){
                    messageNoticeVO=new MessageNoticeVO(messageNoticeDTO,1);
                }else {
                    messageNoticeVO=new MessageNoticeVO(messageNoticeDTO,1);
                }
                messageNoticeVOS.add(messageNoticeVO);
            }
        }

        return messageNoticeVOS;
    }

    /**
     * 判断是否已读
     * @param setName 名
     * @param id 用户ID
     * @return
     */
    public boolean isReadNotice(String setName, Long id){
        SetOperations<String,String > setOps = redis.opsForSet();
        return setOps.isMember(setName, String.valueOf(id));
    }

    /**
     * 存储关于某个公告的已读人员
     * @param setName
     * @param id 用户ID
     */
    public void setRedisSetWithOutTime(String setName,Long id){
        SetOperations<String, String> setOps=redis.opsForSet();
        setOps.add(setName, String.valueOf(id));
    }

    public void deleteUserNoticeInfo(String setName){
        SetOperations<String, String> setOps=redis.opsForSet();
        setOps.remove(setName);
    }



    /**
     * 获取最后一条信息
     * @param ZSetName
     * @return
     */
    public <T> T getLastMessageFromRedis(String ZSetName, Class<T> clazz) {
        // 获取 Redis 的 Sorted Set 操作接口
        ZSetOperations<String, String> zSetOps = redis.opsForZSet();

        // 获取 ZSet 的最大索引位置，获取最后一条数据
        Set<String> dataSet = zSetOps.reverseRange(ZSetName, 0, 0);  // 获取最后一条数据

        if (dataSet != null && !dataSet.isEmpty()) {
            // 反序列化最后一条 JSON 字符串为指定类型的对象
            String jsonString = dataSet.iterator().next();
            T object = JSON.parseObject(jsonString, clazz);
            return object;
        }

        return null;  // 如果数据为空，返回 null
    }


    /**
     * 删除ZSet
     * @param ZSetName ZSet名字
     */
    public void deleteAllMessageFromRedis(String ZSetName){
        redis.delete(ZSetName);
    }

    /**
     * 从redis中删除一条信息
     * @param ZSetName 名字
     * @param messageId 信息ID
     */
    public void deleteOneMessage(String ZSetName,Long messageId){
        // 获取 Redis 的 Sorted Set 操作接口
        ZSetOperations<String, String> zSetOps = redis.opsForZSet();
        // 从 Sorted Set 中移除该成员
        zSetOps.removeRangeByScore(ZSetName,messageId,messageId);
    }

    /**
     * 信息数量增加
     * @param stringName 名字
     */
    public void incrementMessageCount(String stringName) {
        // 使用 setnx 命令，如果键不存在则设置值为 0，并返回 1；如果键存在，则不做任何操作，并返回 0
        redis.opsForValue().setIfAbsent(stringName, "0");
        redis.opsForValue().increment(stringName, 1);
    }

    /**
     * 将未读数量变为0
     * @param stringName 名字
     */
    public void markMessageAsRead(String stringName){
        // 使用 getAndSet 方法，原子性地获取当前值并设置为 0
         redis.opsForValue().getAndSet(stringName, "0");
    }

    /**
     * 获取信息数量
     * @param stringName 名字
     * @return
     */
    public int getMessageCount(String stringName){
        // 从Redis中获取未读消息数量
        String countStr = redis.opsForValue().get(stringName);
        // 将获取的字符串转换为整数，如果为 null 则返回 0
        return countStr != null ? Integer.parseInt(countStr) : 0;
    }


}
