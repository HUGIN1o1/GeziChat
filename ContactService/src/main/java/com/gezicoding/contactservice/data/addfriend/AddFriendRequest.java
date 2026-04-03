package com.gezicoding.contactservice.data.addfriend;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AddFriendRequest {
    private String msg;
}