package com.businessanalysis.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 提供截圖檔案的訪問路徑
        registry.addResourceHandler("/screenshots/**")
                .addResourceLocations("file:screenshots/");
    }
}
