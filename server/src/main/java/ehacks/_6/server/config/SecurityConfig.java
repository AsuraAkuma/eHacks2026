package ehacks._6.server.config;

import java.util.Arrays;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final AppCorsFilter appCorsFilter;

        public SecurityConfig(AppCorsFilter appCorsFilter) {
                this.appCorsFilter = appCorsFilter;
        }

        @Bean
        public FilterRegistrationBean<AppCorsFilter> corsFilterRegistration() {
                FilterRegistrationBean<AppCorsFilter> reg = new FilterRegistrationBean<>(appCorsFilter);
                reg.setOrder(Ordered.HIGHEST_PRECEDENCE);
                reg.addUrlPatterns("/*");
                return reg;
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOrigins(Arrays.asList(
                                "http://localhost:4200",
                                "https://ehacks.kurosan.dev",
                                "https://ehacks.cs.siue.edu"));
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
                configuration.setAllowedHeaders(Arrays.asList("Content-Type", "Authorization", "X-Requested-With",
                                "Accept", "Origin", "X-Judge-Auth"));
                configuration.setExposedHeaders(
                                Arrays.asList("Content-Type", "Authorization", "Set-Cookie", "X-Judge-Auth"));
                configuration.setAllowCredentials(true);
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .addFilterBefore(appCorsFilter, UsernamePasswordAuthenticationFilter.class)
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                                                .sessionFixation(sessionFixation -> sessionFixation.migrateSession()));

                return http.build();
        }
}
