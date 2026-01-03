package com.studio.ASP.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    CorsFilter corsFilter()
	{
		 CorsConfiguration corsConfig = new CorsConfiguration();
		 corsConfig.addAllowedOriginPattern("*");
		 corsConfig.addAllowedMethod(HttpMethod.GET.name());
		 corsConfig.addAllowedMethod(HttpMethod.POST.name());
		 corsConfig.addAllowedHeader(HttpMethod.PUT.name());
		 corsConfig.addAllowedHeader(HttpMethod.DELETE.name());
		 corsConfig.addAllowedMethod(HttpMethod.OPTIONS);
		 
		 corsConfig.addAllowedHeader("*");
		 corsConfig.setAllowCredentials(true);
		 
		 UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		 source.registerCorsConfiguration("/**", corsConfig);
		 
		 return new CorsFilter(source);
	}
}
