package com.company.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TOPIC_NOTIFICATION_CREATED = "notification-created";
    public static final String TOPIC_NOTIFICATION_RETRY = "notification-retry";
    public static final String TOPIC_NOTIFICATION_DEAD_LETTER = "notification-dead-letter";

    @Bean
    public NewTopic notificationCreatedTopic() {
        return TopicBuilder.name(TOPIC_NOTIFICATION_CREATED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationRetryTopic() {
        return TopicBuilder.name(TOPIC_NOTIFICATION_RETRY)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationDeadLetterTopic() {
        return TopicBuilder.name(TOPIC_NOTIFICATION_DEAD_LETTER)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
