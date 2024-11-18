package weilai.team.officialWebSiteApi.entity.post.DTO;

import weilai.team.officialWebSiteApi.entity.post.DO.UserCollect;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollectionWrap implements Serializable {
   public static Map<String, List<UserCollect>> userCollectMap=new HashMap<String, List<UserCollect>>();
}
