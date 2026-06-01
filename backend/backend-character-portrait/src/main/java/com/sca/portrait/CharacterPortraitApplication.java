package com.sca.portrait;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 人物画像模块 - 启动类
 */
@SpringBootApplication(scanBasePackages = {"com.sca"})
@EnableConfigurationProperties
public class CharacterPortraitApplication {

    public static void main(String[] args) {
        SpringApplication.run(CharacterPortraitApplication.class, args);
    }
}
