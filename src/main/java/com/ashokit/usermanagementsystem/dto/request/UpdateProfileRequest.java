package com.ashokit.usermanagementsystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateProfileRequest {

    public static final String PHONE_PATTERN = "^[6-9]\\d{9}$";
    public static final String PIN_PATTERN = "^[1-9][0-9]{5}$";

    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String name;

    @Email(message = "Invalid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(regexp = PHONE_PATTERN, message = "Mobile number must be a valid 10-digit Indian mobile number")
    private String phone;

    @Pattern(regexp = "(?i)^(male|female|other|prefer not to say)$",
            message = "Gender must be one of: Male, Female, Other, Prefer not to say")
    private String gender;

    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    private String designation;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @Pattern(regexp = PIN_PATTERN, message = "Postal code must be a valid 6-digit PIN code")
    private String postalCode;
}
