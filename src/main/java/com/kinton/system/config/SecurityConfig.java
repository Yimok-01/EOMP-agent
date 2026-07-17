package com.kinton.system.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * Spring Security 配置
 * <p>
 * 开放 /api/** 端点用于接收其他主机的监控数据，无需认证。
 * 其他路径保持默认安全策略。
 * </p>
 *
 * @author kinton
 */
@Slf4j
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Value("${remote-api.api-key:}")
    private String apiKey;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（API 调用不需要）
            .csrf().ignoringAntMatchers("/api/**")
            .and()
            // 无状态会话（API 不需要 Session）
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 请求授权
            .authorizeRequests()
                // API 端点允许匿名访问（或者需要 API Key）
                .antMatchers("/api/**").permitAll()
                // Swagger 相关路径
                .antMatchers("/swagger-ui/**", "/swagger-resources/**", "/v3/api-docs/**").permitAll()
                .antMatchers("/druid/**").permitAll()
                // Actuator 健康检查端点（探活使用）
                .antMatchers("/actuator/health").permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            .and()
            // 禁用 HTTP Basic（因为没用默认用户）
            .httpBasic().disable()
            .formLogin().disable();

        log.info("Security 配置加载完成，/api/** 路径已开放匿名访问");
    }
}
