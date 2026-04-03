package com.gezicoding.authenservice.data.common.updateAvatar;

import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UpdateAvatarRequest {
    // AvatarUrl 头像地址
    @NotEmpty(message = "头像地址不能为空")
    public String avatarUrl;
}
