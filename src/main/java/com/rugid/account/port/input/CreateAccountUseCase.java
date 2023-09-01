package com.rugid.account.port.input;

import com.rugid.account.dto.input.AccountKafkaDto;

public interface CreateAccountUseCase {
    void createAccount(AccountKafkaDto accountKafkaDto);
}
