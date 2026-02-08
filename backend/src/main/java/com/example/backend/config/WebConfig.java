package com.example.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Override
  public void addResourceHandlers(@org.springframework.lang.NonNull ResourceHandlerRegistry registry) {
//    registry.addResourceHandler("/webjars/**")
//        .addResourceLocations("classpath:/META-INF/resources/webjars/");

    // Serve frontend assets from the root as well
    registry.addResourceHandler("/**")
        .addResourceLocations("classpath:/META-INF/resources/webjars/frontend/1.0.0/");
  }

  @Override
  public void addViewControllers(@org.springframework.lang.NonNull ViewControllerRegistry registry) {
    // Forward the root path to index.html
    registry.addViewController("/").setViewName("forward:/index.html");

    // Support SPA routing: forward all non-file paths to index.html
    // This handles routes like /callback, /items, etc.
//    registry.addViewController("/{path:[^\\.]*}")
//        .setViewName("forward:/index.html");
//    registry.addViewController("/**/{path:[^\\.]*}")
//        .setViewName("forward:/index.html");
  }
}
