package com.example.social_media.loadtest;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@Profile("loadtest")
public class LTSecurityConfig {

    private final TestFilter testFilter;

    public LTSecurityConfig(TestFilter testFilter) {
        this.testFilter = testFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(config -> config.anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(testFilter, UsernamePasswordAuthenticationFilter.class)
                .cors(Customizer.withDefaults());
        return http.build();
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService vThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
