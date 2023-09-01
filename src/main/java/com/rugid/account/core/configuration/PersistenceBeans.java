package com.rugid.account.core.configuration;

import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.core.adapter.GRPCAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PersistenceBeans {
    @Bean
    AccountPersistenceAdapter accountPersistenceAdapter(AccountRepository repository) {
        return new AccountPersistenceAdapter(repository);
    }

    @Bean
    GRPCAdapter grpcSendService(){
        return new GRPCAdapter();
    }
}
