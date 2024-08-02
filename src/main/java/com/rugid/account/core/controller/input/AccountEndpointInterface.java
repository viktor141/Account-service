package com.rugid.account.core.controller.input;

import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.output.AccountResponse;
import com.rugid.account.validation.Patterns;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;

import java.net.URL;

@Tag(name = "AccountEndpoint", description = "Контроллер для изменения полей аккаунта а также для получения актуальной информации об аккаунте")
public interface AccountEndpointInterface {

    @Operation(
            summary = "Смена имени"
    )
    ResponseEntity<Void> changeName(@Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String name, Account principal);



    @Operation(
            summary = "Смена фамилии"
    )
    ResponseEntity<Void> changeSurname(@Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String surname, Account principal);

    @Operation(
            summary = "Смена аватарки"
    )
    ResponseEntity<Void> changeProfilePicture(URL picture, Account principal);


    @Operation(
            summary = "Смена почты"
    )
    ResponseEntity<Void> changeEmail(@Pattern(regexp = Patterns.EMAIL) String email, Account principal);

    @Operation(
            summary = "Смена даты рождения"
    )
    ResponseEntity<Void> changeDateOfBirth(String dateOfBirthAsString, Account principal);

    @Operation(
            summary = "Получение информации об аккаунте пользователя",
            responses = {
                    @ApiResponse(
                            description = "Информация об аккаунте",
                            responseCode = "200",
                            content = @Content(
                                    examples = {
                                            @ExampleObject(
                                                    value = """
                                                        {
                                                            "id": 3,
                                                            "name": "Anna",
                                                            "surname": "Ivanova",
                                                            "phoneNumber": "89991122334",
                                                            "status": "DISABLED",
                                                            "email": "anna.ivanova@example.com",
                                                            "about": "Anna is a passionate researcher in the field of biotechnology.",
                                                            "profilePicture": "http://example.com/profile/anna_ivanova.jpg",
                                                            "dateOfBirth": "1990-06-15T14:30:00.000+00:00",
                                                            "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwiaWF0IjoxNjEyMzQ1NjAwLCJleHBpIjoxNjEyMzQ5MjAwfQ.AwD4vB-6tBq9PZG3dFvNmLzR1fWrHgkVxOpP9vhDmf8N0YXdp6-8GqlsJZgOk2LkcJz6jZjzG2OTMyR3px4wg"
                                                        }
                                                    """
                                            )
                                    }

                            ))
            }
    )
    ResponseEntity<AccountResponse> getAccount(Account principal);

}