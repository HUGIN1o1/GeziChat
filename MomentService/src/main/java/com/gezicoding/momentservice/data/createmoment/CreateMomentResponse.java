package com.gezicoding.momentservice.data.createmoment;

import java.util.List;

import lombok.Data;
import lombok.experimental.Accessors;



@Data
@Accessors(chain = true)
public class CreateMomentResponse {

    private Long momentId;

    private Long userId;

    private String text;

    private List<String> mediaUrls;

}
