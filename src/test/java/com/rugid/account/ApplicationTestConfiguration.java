package com.rugid.account;

import com.rugid.account.core.adapter.GRPCAdapter;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;


@TestConfiguration
public class ApplicationTestConfiguration {
    @Bean
    GRPCAdapter grpcAdapter() {
        return new GRPCAdapter("test_media_service");
    }


}
