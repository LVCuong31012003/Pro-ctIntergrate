package management.garage.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import management.garage.app.entity.Gender;

import java.time.LocalDate;

@Data
public class UserRequest {
    @NotBlank
    private String fullName;

    @Email
    @NotBlank
    private String email;

    private String phone;

    private LocalDate dob;

    private Gender gender;
}
