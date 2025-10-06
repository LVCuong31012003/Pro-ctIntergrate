package management.garage.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // map /uploads/** -> thư mục ./uploads/
        String root = Paths.get("uploads").toAbsolutePath().toString() + File.separator;
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + root);
    }
}
