package com.rugid.account.core.service;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.Status;
import com.rugid.account.port.input.ChangeAccountInfoUseCase;
import com.rugid.account.port.input.CreateAccountUseCase;
import com.rugid.account.port.input.DeleteAccountEntityUseCase;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import com.rugid.account.port.output.AccountOutputManager;
import jakarta.transaction.Transactional;

import java.io.InputStream;
import java.net.URL;
import java.util.*;

public class AccountService implements GetAccountInfoEntityUseCase, ChangeAccountInfoUseCase,
        CreateAccountUseCase, DeleteAccountEntityUseCase{

    private final AccountOutputManager accountOutputManager;

    public AccountService(AccountOutputManager accountOutputManager) {
        this.accountOutputManager = accountOutputManager;
    }
//    private final FileOutputManager fileOutputManager;
//    public AccountService(AccountOutputManager accountOutputManager, FileOutputManager fileOutputManager;) {
//        this.accountOutputManager = accountOutputManager;
//        this.fileOutputManager = fileOutputManager;
//    }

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
    public void changeStatus(Long userId, Status status) {
        final Account account = accountOutputManager.getById(userId);
        account.setStatus(status);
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

    @Override
    public void changeProfilePicture(Long userId, URL picture) throws Exception {

    }

    @Override
    public void changeProfilePicture(Long userId, InputStream image, String extension) {

    }

//    @Override
//    @Transactional
//    public void changeProfilePicture(Long userId, URL picture) throws Exception {
//        final Account account = accountOutputManager.getById(userId);
//        account.setProfilePicture(fileOutputManager.download(picture));
//        accountOutputManager.save(account);
//    }
//
//    @Override
//    @Transactional
//    public void changeProfilePicture(Long userId, InputStream image, String extension) {
//        final Account account = accountOutputManager.getById(userId);
//        try {
//            account.setProfilePicture(fileOutputManager.save(image, extension));
//        } catch (IOException e) {
//            throw new IllegalStateException("Couldn't save the image", e);
//        }
//        accountOutputManager.save(account);
//    }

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

//    @Override
//    public List<Account> getAll(SearchParameters searchParameters) {
//        return accountOutputManager.getAll(searchParameters);
//    }

    @Override
    public List<Account> getAllByIds(List<Long> ids) {
        return accountOutputManager.getAllByIds(ids);
    }


    @Override
    public Account getByPhoneNumber(String phoneNumber) {
        return accountOutputManager.getByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new NoSuchElementException(String.format(
                        "Account with phone number %s not found",
                        phoneNumber)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        accountOutputManager.delete(id);
    }

}
