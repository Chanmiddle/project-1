package com.nearbyaccommodation.config;

import com.nearbyaccommodation.security.RbacInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final RbacInterceptor rbacInterceptor;
    private final String snapshotsMediaLocation;

    public WebMvcConfig(
            RbacInterceptor rbacInterceptor,
            @Value("${app.snapshots.media-location:file:./media/snapshots/}") String snapshotsMediaLocation
    ) {
        this.rbacInterceptor = rbacInterceptor;
        this.snapshotsMediaLocation = snapshotsMediaLocation.endsWith("/") ? snapshotsMediaLocation : snapshotsMediaLocation + "/";
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rbacInterceptor)
                .addPathPatterns(
                        "/api/admin/**",
                        "/api/devices",
                        "/api/rooms",
                        "/api/snapshots",
                        "/api/reports",
                        "/api/support/tickets",
                        "/api/map-coordinates"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:8080", "http://localhost:3000", "http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Authorization", "X-Requested-With")
                .exposedHeaders("Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/media/snapshots/**")
                .addResourceLocations(snapshotsMediaLocation);
    }
}
