package com.rugid.account.core.configuration;

import com.rugid.account.dto.input.AuthDetails;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;



import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    String server;
    @Bean
    public Map<String, Object> consumerUserConfig() {
        return null;
    }

    @Bean
    public ConsumerFactory<Long, AuthDetails> userConsumerFactory() {
        return null;
    }

    @Bean
    public KafkaListenerContainerFactory userKafkaListenerContainerFactory() {
        return null;
    }
}
