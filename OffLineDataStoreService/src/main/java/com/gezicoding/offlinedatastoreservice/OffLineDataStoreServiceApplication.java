package com.gezicoding.offlinedatastoreservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.gezicoding.offlinedatastoreservice.mapper")
public class OffLineDataStoreServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OffLineDataStoreServiceApplication.class, args);
    }

}
