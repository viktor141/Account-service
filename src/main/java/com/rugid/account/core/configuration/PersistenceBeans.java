package com.rugid.account.core.configuration;

import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import com.rugid.account.core.adapter.GRPCAdapter;
import com.rugid.account.core.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PersistenceBeans {

    @Value("${grpc.server}")
    private String mediaServer;

    @Bean
    AccountPersistenceAdapter accountPersistenceAdapter(AccountRepository repository) {
        return new AccountPersistenceAdapter(repository);
    }

    @Bean
    GRPCAdapter grpcSendService() {
        return new GRPCAdapter(mediaServer);
    }
}
