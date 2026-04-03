package com.gezicoding.contactservice.data.applylist;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class ApplyListResponse {
    private long total;

    private List<applyFriend> data;
}