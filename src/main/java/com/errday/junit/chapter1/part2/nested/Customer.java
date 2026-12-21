package com.errday.junit.chapter1.part2.nested;


import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class Customer {
    private Gender gender;
    private String firstName;
    private String lastName;
    private String middleName;
    private LocalDate becomeCustomer;

    public static CustomerBuilder builder(Gender gender, String firstName, String lastName) {
        return new CustomerBuilder().gender(gender).firstName(firstName).lastName(lastName);
    }
}
