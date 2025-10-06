package management.garage.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Tên đăng nhập không được để trống")
    private String username;

    @NotBlank @Email(message = "Email không hợp lệ")
    private String email;

    @NotBlank @Size(min=6, message="Mật khẩu tối thiểu 6 ký tự")
    private String password;

    @NotBlank
    private String confirmPassword;

    private String fullName;
    private String phone;
}
