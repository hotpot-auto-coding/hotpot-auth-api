package com.hotpot.frank.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hotpot.frank.auth.mapper")
public class HotpotAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotpotAuthApplication.class, args);
    }
}
