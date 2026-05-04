package com.library.library_management_system.config;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ActuatorSecurityConfig {

    @Bean
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(EndpointRequest.toAnyEndpoint())
                .authorizeHttpRequests(authorize -> authorize
                        // Публичные эндпоинты
                        .requestMatchers(EndpointRequest.to("health", "info", "prometheus"))
                        .permitAll()

                        // Метрики доступны для MONITOR и ADMIN
                        .requestMatchers(EndpointRequest.to("metrics"))
                        .hasAnyRole("MONITOR", "ADMIN")

                        // Чувствительные эндпоинты только для ADMIN
                        .requestMatchers(EndpointRequest.to("env", "loggers", "configprops", "beans"))
                        .hasRole("ADMIN")

                        // Все остальные actuator эндпоинты требуют аутентификации
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
