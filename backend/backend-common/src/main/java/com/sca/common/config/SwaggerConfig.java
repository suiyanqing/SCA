package com.sca.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 配置
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("社交沟通评估平台 - API文档")
                        .description("SocialCommunicationAssessment 后端RESTful API接口文档")
                        .version("V1.0.0")
                        .contact(new Contact()
                                .name("SCA Team")));
    }
}
