package com.gezicoding.realtimecommunicationservice.model.dto;


import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class LogoutData{

    private Integer userUuid;
}
