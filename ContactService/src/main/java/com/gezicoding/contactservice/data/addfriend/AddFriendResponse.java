package com.gezicoding.contactservice.data.addfriend;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class AddFriendResponse {
    // public static final Integer REVERSE_CODE = 1203;
    private String msg;
}