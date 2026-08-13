package org.example.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author : XR
 * @date :2026/8/13 13:42
 * @description :TODO
 */
@Data
public class UserVo {
    @Schema(description = "用户id")
    private Integer id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "联系方式")
    private String phone;

    @Schema(description = "用户头像")
    @JsonProperty("user_pic")
    private String userPic;

    @Schema(description = "微信openid")
    @JsonProperty("open_id")
    private String openid;

    @Schema(description = "记账总笔数")
    private Long billCount;

    @Schema(description = "记账总天数")
    private Long accountingDates;

    @Schema(description = "逻辑删除")
    private Integer deleted;

    @Schema(description = "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;

    @Schema(description = "修改时间")
    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}
