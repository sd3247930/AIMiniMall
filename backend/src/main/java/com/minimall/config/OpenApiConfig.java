package com.minimall.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 文档配置
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI minimallOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mini Mall API")
                        .version("1.0.0")
                        .description("微型商城后端接口文档（访问 /swagger-ui.html）"));
    }
}
