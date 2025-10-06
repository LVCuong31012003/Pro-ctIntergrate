package management.garage.app.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Integer id;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private int isActive;
    private LocalDateTime createdAt;
}
