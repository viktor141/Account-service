package com.rugid.account;

import com.rugid.account.core.controller.input.AccountEndpoint;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import com.rugid.account.port.output.AccountOutputManager;
import com.rugid.account.port.output.GRPCOutputManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest
@ActiveProfiles("test")
class AccountServiceApplicationTests {

    @Autowired
    private AccountOutputManager accountOutputManager;
    @Qualifier("grpcSendService")
    @Autowired
    private GRPCOutputManager grpcOutputManager;
    @Autowired
    private GetAccountInfoEntityUseCase getAccountInfoEntityUseCase;
    @Autowired
    AccountEndpoint endpoint;
    @Test
    void contextLoad(){
        assertNotNull(accountOutputManager);
        assertNotNull(grpcOutputManager);
        assertNotNull(getAccountInfoEntityUseCase);
        assertNotNull(endpoint);
    }
}
