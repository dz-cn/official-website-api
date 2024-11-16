package weilai.team.officialWebSiteApi.util;

import com.alibaba.fastjson2.JSON;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.Map;

@Component  //将 RedisUtil 类交给 IOC 容器管理，这样再使用是，就可以不用 new 而是注入的方式使用
public class RedisUtil {
    @Resource  // 注入 StringRedisTemplate 类
    private StringRedisTemplate redis;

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
}
