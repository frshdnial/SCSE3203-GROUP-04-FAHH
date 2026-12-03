package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** M1/M5 additions. The team's WebConfig still guards /customer/**, /officer/** and /admin/**. */
@Configuration
public class M1M5WebConfig implements WebMvcConfigurer {
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new SignedInInterceptor()).addPathPatterns("/settings", "/settings/**");
	}
}
