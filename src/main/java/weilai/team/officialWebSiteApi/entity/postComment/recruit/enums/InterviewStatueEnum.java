package weilai.team.officialWebSiteApi.entity.postComment.recruit.enums;

import lombok.Data;

/**
 * @author lzw
 * @date 2024/11/12 21:20
 * @description 作用：面试的状态
 */
public enum InterviewStatueEnum {


    WAIT_ARRANGE(0,"待安排"),
    REGISTER_FAIL(1,"报名失败"),
    WAIT_INTERVIEW(2,"待面试"),
    INTERVIEW_PASS(3,"面试通过"),
    WAIT_SECOND_INTERVIEW(4,"待二面"),
    ELIMINATED(5,"淘汰");

    private final Integer code;

    private final String message;

    InterviewStatueEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

}
