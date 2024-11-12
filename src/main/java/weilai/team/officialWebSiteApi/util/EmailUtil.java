package weilai.team.officialWebSiteApi.util;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;

/**
 * ClassName:EmailUtil
 * Description:
 *
 * @Author:独酌
 * @Create:2024/8/24 20:46
 */
public class EmailUtil {

    private static final String logo = "项目logo图片";

    /**
     * 获取验证码
     * @param email 邮箱
     * @param javaMailSender 从springBoot中注入的邮件配置
     * @return 验证码
     */
    public static String getCode(String email,JavaMailSender javaMailSender){
        //发送验证码，返回验证码
        String code = UUID.randomUUID().toString().substring(0,6);
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            //设置内容时 HTML 格式
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,true);
            helper.setTo(email);
            helper.setSubject("未来软件工作室");
            //设置是 HTML 格式
            helper.setText("<!DOCTYPE html>\n" +
                    "<html lang=\"en\">\n" +
                    "<head>\n" +
                    "    <meta charset=\"UTF-8\">\n" +
                    "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                    "    <title>Email Verification</title>\n" +
                    "    <style>\n" +
                    "        body {\n" +
                    "            font-family: Arial, sans-serif;\n" +
                    "            background-color: #f4f4f4;\n" +
                    "            margin: 0;\n" +
                    "            padding: 0;\n" +
                    "        }\n" +
                    "        .container {\n" +
                    "            width: 600px;\n" +
                    "            margin: 20px auto;\n" +
                    "            background-color: #ffffff;\n" +
                    "            border-radius: 8px;\n" +
                    "            box-shadow: 0 0 10px rgba(0,0,0,0.1);\n" +
                    "            padding: 20px;\n" +
                    "            text-align: center;\n" +
                    "        }\n" +
                    "        .logo {\n" +
                    "            max-width: 150px;\n" +
                    "            margin: 20px 0;\n" +
                    "        }\n" +
                    "        .header {\n" +
                    "            font-size: 30px;\n" +
                    "            font-weight: bold;\n" +
                    "            color: black;\n" +
                    "        }\n" +
                    "        .verification-code {\n" +
                    "            font-size: 28px;\n" +
                    "            font-weight: bold;\n" +
                    "            color: #4A90E2;\n" +
                    "            background: #f0f8ff;\n" +
                    "            padding: 15px;\n" +
                    "            border-radius: 8px;\n" +
                    "            margin-top: 50px;\n" +
                    "            margin-bottom: 30px;\n" +
                    "        }\n" +
                    "\n" +
                    "        /* 定义轻微跳动动画 */\n" +
                    "        @keyframes gentleBounce {\n" +
                    "            0%, 100% {\n" +
                    "                transform: translateY(0);\n" +
                    "            }\n" +
                    "            50% {\n" +
                    "                transform: translateY(-5px); /* 减小跳动幅度 */\n" +
                    "            }\n" +
                    "        }\n" +
                    "\n" +
                    "        /* 应用轻微跳动动画到验证码 */\n" +
                    "        .verification-code {\n" +
                    "            animation: gentleBounce 2s infinite; /* 使用新的轻微跳动动画 */\n" +
                    "        }\n" +
                    "\n" +
                    "        .details {\n" +
                    "            font-size: 14px;\n" +
                    "            color: #666;\n" +
                    "            line-height: 1.6;\n" +
                    "        }\n" +
                    "        .details ul {\n" +
                    "            list-style-type: none; /* 移除默认的项目符号 */\n" +
                    "            padding: 0; /* 移除内边距 */\n" +
                    "            margin: 0; /* 移除外边距 */\n" +
                    "        }\n" +
                    "        .details li {\n" +
                    "            margin-bottom: 10px; /* 给列表项增加间距 */\n" +
                    "        }\n" +
                    "        .footer {\n" +
                    "            margin-top: 20px;\n" +
                    "            font-size: 12px;\n" +
                    "            color: #999;\n" +
                    "            line-height: 1.4;\n" +
                    "        }\n" +
                    "        .footer a {\n" +
                    "            color: #4A90E2;\n" +
                    "            text-decoration: none;\n" +
                    "        }\n" +
                    "        .footer a:hover {\n" +
                    "            text-decoration: underline;\n" +
                    "        }\n" +
                    "        .date {\n" +
                    "            font-style: italic;\n" +
                    "            margin-bottom: 20px;\n" +
                    "        }\n" +
                    "\n" +
                    "        .timer .item{\n" +
                    "            font-size: 24px;\n" +
                    "            font-weight: bold;\n" +
                    "            color: #067d17;\n" +
                    "            position: absolute;\n" +
                    "            opacity: 0;\n" +
                    "            animation:flash 1s;\n" +
                    "        }\n" +
                    "\n" +
                    "        .timer .item:nth-child(2){\n" +
                    "            animation-delay: 1s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(3) {\n" +
                    "            animation-delay: 2s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(4){\n" +
                    "            animation-delay: 3s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(5){\n" +
                    "            animation-delay: 4s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(6){\n" +
                    "            animation-delay: 5s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(7){\n" +
                    "            animation-delay: 6s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(8){\n" +
                    "            animation-delay: 7s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(9){\n" +
                    "            animation-delay: 8s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(10){\n" +
                    "            animation-delay: 9s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(11){\n" +
                    "            animation-delay: 10s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(12){\n" +
                    "            animation-delay: 11s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(13){\n" +
                    "            animation-delay: 12s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(14){\n" +
                    "            animation-delay: 13s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(15){\n" +
                    "            animation-delay: 14s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(16){\n" +
                    "            animation-delay: 15s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(17){\n" +
                    "            animation-delay: 16s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(18){\n" +
                    "            animation-delay: 17s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(19){\n" +
                    "            animation-delay: 18s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(20){\n" +
                    "            animation-delay: 19s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(21){\n" +
                    "            animation-delay: 20s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(22){\n" +
                    "            animation-delay: 21s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(23){\n" +
                    "            animation-delay: 22s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(24){\n" +
                    "            animation-delay: 23s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(25){\n" +
                    "            animation-delay: 24s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(26){\n" +
                    "            animation-delay: 25s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(27){\n" +
                    "            animation-delay: 26s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(28){\n" +
                    "            animation-delay: 27s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(29){\n" +
                    "            animation-delay: 28s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(30){\n" +
                    "            animation-delay: 29s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(31){\n" +
                    "            animation-delay: 30s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(32){\n" +
                    "            animation-delay: 31s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(33){\n" +
                    "            animation-delay: 32s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(34){\n" +
                    "            animation-delay: 33s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(35){\n" +
                    "            animation-delay: 34s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(36){\n" +
                    "            animation-delay: 35s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(37){\n" +
                    "            animation-delay: 36s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(38){\n" +
                    "            animation-delay: 37s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(39){\n" +
                    "            animation-delay: 38s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(40){\n" +
                    "            animation-delay: 39s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(41){\n" +
                    "            animation-delay: 40s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(42){\n" +
                    "            animation-delay: 41s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(43){\n" +
                    "            animation-delay: 42s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(44){\n" +
                    "            animation-delay: 43s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(45){\n" +
                    "            animation-delay: 44s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(46){\n" +
                    "            animation-delay: 45s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(47){\n" +
                    "            animation-delay: 46s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(48){\n" +
                    "            animation-delay: 47s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(49){\n" +
                    "            animation-delay: 48s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(50){\n" +
                    "            animation-delay: 49s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(51){\n" +
                    "            animation-delay: 50s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(52){\n" +
                    "            animation-delay: 51s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(53){\n" +
                    "            animation-delay: 52s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(54){\n" +
                    "            animation-delay: 53s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(55){\n" +
                    "            animation-delay: 54s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(56){\n" +
                    "            animation-delay: 55s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(57){\n" +
                    "            animation-delay: 56s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(58){\n" +
                    "            animation-delay: 57s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(59){\n" +
                    "            animation-delay: 58s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(60){\n" +
                    "            animation-delay: 59s;\n" +
                    "        }\n" +
                    "        .timer .item:nth-child(61){\n" +
                    "            animation-duration: 3155760000s;\n" +
                    "            animation-delay: 60s;\n" +
                    "        }\n" +
                    "        /* 计时器样式 */\n" +
                    "        .timer {\n" +
                    "            font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;\n" +
                    "            background-color: #f0f8ff;\n" +
                    "            padding: 12px 14px;\n" +
                    "            border-radius: 30px;\n" +
                    "            border: 2px solid #f0f8ff;\n" +
                    "            width: 168px;\n" +
                    "            height: 35px;\n" +
                    "            text-align: center;\n" +
                    "            margin-left: 200px;\n" +
                    "            margin-top: 0;\n" +
                    "            margin-bottom: 70px;\n" +
                    "            animation: flash 1s; /* 应用闪烁动画，持续时间1秒，无限循环 */\n" +
                    "        }\n" +
                    "        /* 定义闪烁动画 */\n" +
                    "        @keyframes flash {\n" +
                    "            0%, 100% { opacity: 1; }\n" +
                    "            50% { opacity: 0.5; }\n" +
                    "        }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "<div class=\"container\">\n" +
                    "    <img src=\"" + logo + "\" alt=\"Company Logo\" class=\"logo\">\n" +
                    "    <div class=\"header\">您的验证码为</div>\n" +
                    "    <div class=\"verification-code\">"+ code +"</div>\n" +
                    "    <div class=\"timer\">\n" +
                    "        <div class=\"item\">有效时间：1:00</div>\n" +
                    "        <div class=\"item\">有效时间：0:59</div>\n" +
                    "        <div class=\"item\">有效时间：0:58</div>\n" +
                    "        <div class=\"item\">有效时间：0:57</div>\n" +
                    "        <div class=\"item\">有效时间：0:56</div>\n" +
                    "        <div class=\"item\">有效时间：0:55</div>\n" +
                    "        <div class=\"item\">有效时间：0:54</div>\n" +
                    "        <div class=\"item\">有效时间：0:53</div>\n" +
                    "        <div class=\"item\">有效时间：0:52</div>\n" +
                    "        <div class=\"item\">有效时间：0:51</div>\n" +
                    "        <div class=\"item\">有效时间：0:50</div>\n" +
                    "        <div class=\"item\">有效时间：0:49</div>\n" +
                    "        <div class=\"item\">有效时间：0:48</div>\n" +
                    "        <div class=\"item\">有效时间：0:47</div>\n" +
                    "        <div class=\"item\">有效时间：0:46</div>\n" +
                    "        <div class=\"item\">有效时间：0:45</div>\n" +
                    "        <div class=\"item\">有效时间：0:44</div>\n" +
                    "        <div class=\"item\">有效时间：0:43</div>\n" +
                    "        <div class=\"item\">有效时间：0:42</div>\n" +
                    "        <div class=\"item\">有效时间：0:41</div>\n" +
                    "        <div class=\"item\">有效时间：0:40</div>\n" +
                    "        <div class=\"item\">有效时间：0:39</div>\n" +
                    "        <div class=\"item\">有效时间：0:38</div>\n" +
                    "        <div class=\"item\">有效时间：0:37</div>\n" +
                    "        <div class=\"item\">有效时间：0:36</div>\n" +
                    "        <div class=\"item\">有效时间：0:35</div>\n" +
                    "        <div class=\"item\">有效时间：0:34</div>\n" +
                    "        <div class=\"item\">有效时间：0:33</div>\n" +
                    "        <div class=\"item\">有效时间：0:32</div>\n" +
                    "        <div class=\"item\">有效时间：0:31</div>\n" +
                    "        <div class=\"item\">有效时间：0:30</div>\n" +
                    "        <div class=\"item\">有效时间：0:29</div>\n" +
                    "        <div class=\"item\">有效时间：0:28</div>\n" +
                    "        <div class=\"item\">有效时间：0:27</div>\n" +
                    "        <div class=\"item\">有效时间：0:26</div>\n" +
                    "        <div class=\"item\">有效时间：0:25</div>\n" +
                    "        <div class=\"item\">有效时间：0:24</div>\n" +
                    "        <div class=\"item\">有效时间：0:23</div>\n" +
                    "        <div class=\"item\">有效时间：0:22</div>\n" +
                    "        <div class=\"item\">有效时间：0:21</div>\n" +
                    "        <div class=\"item\">有效时间：0:20</div>\n" +
                    "        <div class=\"item\">有效时间：0:19</div>\n" +
                    "        <div class=\"item\">有效时间：0:18</div>\n" +
                    "        <div class=\"item\">有效时间：0:17</div>\n" +
                    "        <div class=\"item\">有效时间：0:16</div>\n" +
                    "        <div class=\"item\">有效时间：0:15</div>\n" +
                    "        <div class=\"item\">有效时间：0:14</div>\n" +
                    "        <div class=\"item\">有效时间：0:13</div>\n" +
                    "        <div class=\"item\">有效时间：0:12</div>\n" +
                    "        <div class=\"item\">有效时间：0:11</div>\n" +
                    "        <div class=\"item\">有效时间：0:10</div>\n" +
                    "        <div class=\"item\">有效时间：0:09</div>\n" +
                    "        <div class=\"item\">有效时间：0:08</div>\n" +
                    "        <div class=\"item\">有效时间：0:07</div>\n" +
                    "        <div class=\"item\">有效时间：0:06</div>\n" +
                    "        <div class=\"item\">有效时间：0:05</div>\n" +
                    "        <div class=\"item\">有效时间：0:04</div>\n" +
                    "        <div class=\"item\">有效时间：0:03</div>\n" +
                    "        <div class=\"item\">有效时间：0:02</div>\n" +
                    "        <div class=\"item\">有效时间：0:01</div>\n" +
                    "        <div class=\"item\" style=\"margin-left: 50px;color: red\">已过期</div>\n" +
                    "    </div>\n" +
                    "    <div class=\"details\">\n" +
                    "        <p>为了验证您的电子邮件地址，请使用上面的验证码完成此过程</p>\n" +
                    "        <p><strong>注意:</strong></p>\n" +
                    "        <ul>\n" +
                    "            <li>验证码有效时间为 1 分钟</li>\n" +
                    "            <li>如果您没有进行此操作，请忽略此电子邮件</li>\n" +
                    "            <li>出于安全考虑，请勿泄露验证码</li>\n" +
                    "        </ul>\n" +
                    "        <p class=\"date\">发送于: "+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +"</p>\n" +
                    "    </div>\n" +
                    "    <div class=\"footer\">\n" +
                    "        <p>感谢使用</p>\n" +
                    "        <p><a href=\"http://49.232.183.67\" target=\"_blank\">未来软件工作室</a></p>\n" +
                    "        <p>我们致力于为您提供卓越的体验</p>\n" +
                    "    </div>\n" +
                    "</div>\n" +
                    "</body>\n" +
                    "</html>\n",true);
            javaMailSender.send(mimeMessage);
        } catch (MessagingException e) {
            LogUtil.Error("创建 MimeMessageHelper 类时，出现异常",e);
        }
        return code;
    }
}
