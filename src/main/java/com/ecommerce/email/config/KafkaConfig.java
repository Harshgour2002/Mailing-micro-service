package com.ecommerce.email.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic orderConfirmedTopic() {
        return TopicBuilder.name("order-confirmed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderConfirmedDlqTopic() {
        return TopicBuilder.name("order-confirmed.DLT").partitions(3).replicas(1).build();
    }
}
