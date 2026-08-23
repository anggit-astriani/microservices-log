package com.programming.anggit.product_service.config;

import com.programming.anggit.product_service.logging.DatabaseLogWriter;
import com.programming.anggit.product_service.logging.LogDbClient;
import com.programming.anggit.shared_log_lib.exception.GlobalExceptionHandler;
import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.helper.ServiceLogHelper;
import com.programming.anggit.shared_log_lib.middleware.CorrelationIdFilter;
import com.programming.anggit.shared_log_lib.middleware.RequestCachingFilter;
import com.programming.anggit.shared_log_lib.spi.LogWriter;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;

@Configuration
@Import(GlobalExceptionHandler.class)
public class LogConfig {

    @Value("${log.datasource.jdbc-url}")
    private String jdbcUrl;

    @Value("${log.datasource.username}")
    private String username;

    @Value("${log.datasource.password}")
    private String password;

    @Value("${log.datasource.maximum-pool-size}")
    private int maximumPoolSize;

    @Value("${spring.application.name}")
    private String serviceName;

    @Value("${app.service-prefix}")
    private String servicePrefix;

    @Bean(name = "logDataSource")
    public DataSource logDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(maximumPoolSize);
        config.setPoolName(serviceName + "-log-pool");
        return new HikariDataSource(config);
    }

    @Bean(name = "logJdbcTemplate")
    public JdbcTemplate logJdbcTemplate(@Qualifier("logDataSource") DataSource logDataSource) {
        return new JdbcTemplate(logDataSource);
    }

    @Bean
    public LogDbClient logDbClient(@Qualifier("logJdbcTemplate") JdbcTemplate logJdbcTemplate) {
        return new LogDbClient(logJdbcTemplate);
    }

    @Bean
    public LogWriter logWriter(LogDbClient logDbClient) {
        return new DatabaseLogWriter(logDbClient);
    }

    @Bean
    public LogHelper logHelper(LogWriter logWriter, ObjectMapper objectMapper) {
        return new LogHelper(logWriter, objectMapper, serviceName);
    }

    @Bean
    public ServiceLogHelper serviceLogHelper(LogHelper logHelper) {
        return new ServiceLogHelper(logHelper);
    }

    @Bean
    public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilter() {
        FilterRegistrationBean<CorrelationIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new CorrelationIdFilter(servicePrefix));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.setName("correlationIdFilter");
        return registration;
    }

    @Bean
    public FilterRegistrationBean<RequestCachingFilter> requestCachingFilter() {
        FilterRegistrationBean<RequestCachingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RequestCachingFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        registration.setName("requestCachingFilter");
        return registration;
    }

}
