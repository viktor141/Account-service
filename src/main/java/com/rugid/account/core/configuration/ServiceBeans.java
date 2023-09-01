package com.rugid.account.core.configuration;

import com.rugid.account.core.service.AccountService;
import com.rugid.account.port.output.AccountOutputManager;
import com.rugid.account.port.output.GRPCOutputManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceBeans {
    @Bean
    AccountService accountService(AccountOutputManager accountOutputManager,
                                  GRPCOutputManager grpcOutputManager) {
        return new AccountService(accountOutputManager, grpcOutputManager);
    }
}
