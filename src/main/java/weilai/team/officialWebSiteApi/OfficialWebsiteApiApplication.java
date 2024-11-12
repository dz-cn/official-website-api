package weilai.team.officialWebSiteApi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("weilai.team.officialWebSiteApi.mapper")
public class OfficialWebsiteApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(OfficialWebsiteApiApplication.class, args);
    }

}
