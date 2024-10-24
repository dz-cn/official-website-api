package weilai.team.officialWebSiteApi.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(LogUtil.class);

    public static void Error(String message,Throwable e) {
        LOGGER.error(message,e);
    }

    public static void info(String message) {
        LOGGER.error(message);
    }
}
