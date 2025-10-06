package management.garage.app.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import management.garage.app.dto.request.UserRequest;
import management.garage.app.dto.response.TripResponse;
import management.garage.app.dto.response.UserResponse;
import management.garage.app.entity.BusStatus;
import management.garage.app.entity.Trip;
import management.garage.app.entity.User;
import management.garage.app.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder encoder;

    public Page<UserResponse> list(String q, Pageable pageable) {
        return userRepository.search(q, 1, pageable).map(this::toResponse);
    }

    @Transactional
    public void softDelete(Integer id) {
        var bus = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy tài khoản id=" + id));
        bus.setIsActive(0);
    }

    private UserResponse toResponse(User u){
        UserResponse r = new UserResponse();
        r.setId(u.getId());
        r.setFullName(u.getFullName());
        r.setEmail(u.getEmail());
        r.setPhone(u.getPhone());
        r.setCreatedAt(u.getCreatedAt());
        r.setIsActive(u.getIsActive());
        r.setRole(u.getRoles().toString());
        return r;
    }
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
    public void updateProfile(String username, UserRequest updatedData) {
        User user = getByUsername(username);
        user.setFullName(updatedData.getFullName());
        user.setEmail(updatedData.getEmail());
        user.setPhone(updatedData.getPhone());
        user.setDob(updatedData.getDob());
        user.setGender(updatedData.getGender());
        userRepository.save(user);
    }
    @Transactional
    public boolean sendOtp(String email) {
        String pass = String.valueOf(new Random().nextInt(900000) + 100000);
        User user = userRepository.findByEmailAndIsActive(email, 1)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản!"));
        user.setPasswordHash(encoder.encode(pass));

        userRepository.save(user);

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("Cấp lại mật khẩu");
        msg.setText("Mật khẩu mới của bạn là: " + pass );
        mailSender.send(msg);

        return true;
    }

}
