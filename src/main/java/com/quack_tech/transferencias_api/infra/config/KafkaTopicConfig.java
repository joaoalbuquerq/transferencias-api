package com.quack_tech.transferencias_api.infra.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic transferenciasTopic() {
        return TopicBuilder.name("transferencias.criadas")
                .partitions(3)
                .build();
    }

}
