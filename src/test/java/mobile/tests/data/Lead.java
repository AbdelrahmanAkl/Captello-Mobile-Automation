package mobile.tests.data;

import com.github.javafaker.Faker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Lead(String firstName, String lastName, String email, String phone, String jobTitle) {

    private static final Faker FAKER = new Faker();

    public static Lead random() {
        String runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmssSSS"));
        String firstName = FAKER.name().firstName().replaceAll("[^A-Za-z]", "");
        String lastName = FAKER.name().lastName().replaceAll("[^A-Za-z]", "");
        return new Lead(
                firstName,
                lastName,
                ("qa." + firstName + "." + lastName + "." + runId + "@example.com").toLowerCase(),
                FAKER.numerify("555#######"),
                FAKER.job().title());
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}
