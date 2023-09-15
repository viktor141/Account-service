package com.rugid.account.core.service;

import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.input.AccountKafkaDto;
import com.rugid.account.port.input.ChangeAccountInfoUseCase;
import com.rugid.account.port.input.CreateAccountUseCase;
import com.rugid.account.port.input.DeleteAccountEntityUseCase;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import com.rugid.account.port.output.AccountOutputManager;
import com.rugid.account.port.output.GRPCOutputManager;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;

import java.net.URL;
import java.util.Date;
import java.util.List;

@Slf4j
public class AccountService implements GetAccountInfoEntityUseCase, ChangeAccountInfoUseCase,
        CreateAccountUseCase, DeleteAccountEntityUseCase {

    private final AccountOutputManager accountOutputManager;
    private final GRPCOutputManager grpcOutputManager;

    public AccountService(AccountOutputManager accountOutputManager, GRPCOutputManager grpcOutputManager) {
        this.accountOutputManager = accountOutputManager;
        this.grpcOutputManager = grpcOutputManager;
    }


    @KafkaListener(topics = "auth_details", groupId = "1")
    public void getAccountFromKafka(@Payload AccountKafkaDto accountKafkaDto,
                                    @Header(KafkaHeaders.LISTENER_INFO) String info) {
        if (info.equals("CREATE")) {
            createAccount(accountKafkaDto);
        }
        if (info.equals("UPDATE")) {
            changeBasicInfo(accountKafkaDto);
        }
        if (info.equals("DELETE")) {
            delete(accountKafkaDto.id());
        } else {
            String exeption = "Unsupported header";
            log.error(exeption);
            throw new KafkaException("Unsupported header");
        }
    }

    @Override
    @Transactional
    public void changeName(Long userId, String name) {
        final Account account = getById(userId);
        account.setName(name);
        accountOutputManager.save(account);
    }

    @Override
    @Transactional
    public void changeSurname(Long userId, String surname) {
        final Account account = accountOutputManager.getById(userId);
        account.setSurname(surname);
        accountOutputManager.save(account);
    }


    @Override
    @Transactional
    public void changeEmail(Long userId, String email) {
        final Account account = accountOutputManager.getById(userId);
        account.setEmail(email);
        accountOutputManager.save(account);
    }

    @Override
    @Transactional
    public void changeAbout(Long userId, String about) {
        final Account account = accountOutputManager.getById(userId);
        account.setAbout(about);
        accountOutputManager.save(account);
    }

    @Transactional
    public void changeBasicInfo(AccountKafkaDto dto) {
        Account account = accountOutputManager.getById(dto.id());
        if (!account.getPhoneNumber().equals(dto.phoneNumber())) {
            account.setPhoneNumber(account.getPhoneNumber());
        }
        if (!account.getStatus().equals(dto.status())) {
            account.setStatus(dto.status());
        }
        accountOutputManager.save(account);
    }

    @Override
    public void changeProfilePicture(Long userId, URL picture) {
        Account account = getById(userId);
        if (account.getProfilePicture() != null) {
            grpcOutputManager.sendDeletePictureMessage(account.getProfilePicture());
        }
        account.setProfilePicture(picture);
        accountOutputManager.save(account);
    }

    @Override
    @Transactional
    public void changeDateOfBirth(Long id, Date dateOfBirth) {
        final Account account = accountOutputManager.getById(id);
        account.setDateOfBirth(dateOfBirth);
        accountOutputManager.save(account);
    }

    @Override
    public Account getById(Long id) {
        return accountOutputManager.getById(id);
    }

    @Override
    public List<Account> getAll() {
        return accountOutputManager.getAll();
    }

    @Override
    public List<Account> getAllByIds(List<Long> ids) {
        return accountOutputManager.getAllByIds(ids);
    }

    @Override
    public Account getByPhoneNumber(String phoneNumber) {
        return accountOutputManager.getByPhoneNumber(phoneNumber);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Account account = accountOutputManager.getById(id);
        if (account.getProfilePicture() != null) {
            grpcOutputManager.sendDeletePictureMessage(account.getProfilePicture());
        }
        accountOutputManager.delete(id);
    }

    @Override
    @Transactional
    public void createAccount(AccountKafkaDto accountKafkaDto) {
        if (!accountOutputManager.exist(accountKafkaDto.id())) {
            accountOutputManager.save(
                    new Account(accountKafkaDto.id(),
                            accountKafkaDto.phoneNumber()
                    )
            );
        }
    }
}
