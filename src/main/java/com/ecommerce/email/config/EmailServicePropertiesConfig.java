package com.ecommerce.email.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({SecurityProperties.class, MailProperties.class})
public class EmailServicePropertiesConfig {
}
