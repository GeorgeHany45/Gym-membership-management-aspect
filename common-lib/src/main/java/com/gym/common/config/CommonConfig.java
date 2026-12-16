package com.gym.common.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/** Import this in every service: it loads all shared aspects, the JWT filter and the error handler. */
@Configuration
@ComponentScan("com.gym.common")
@EnableAspectJAutoProxy
public class CommonConfig {
}