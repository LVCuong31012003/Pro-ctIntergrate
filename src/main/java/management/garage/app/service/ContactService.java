package management.garage.app.service;

import lombok.RequiredArgsConstructor;
import management.garage.app.entity.ContactMessage;
import management.garage.app.entity.ContactStatus;
import management.garage.app.repository.ContactMessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ContactService {
    private final ContactMessageRepository repo;
    private final JavaMailSender mailSender;

    // Public: ghi nhận phản hồi
    public ContactMessage create(ContactMessage input) {
        input.setStatus(ContactStatus.NEW);
        input.setCreatedAt(LocalDateTime.now());
        input.setFullName(input.getFullName());
        input.setEmail(input.getEmail());
        input.setPhone(input.getPhone());
        input.setMessage(input.getMessage());
        return repo.save(input);
    }

    // Admin: list/search/sort
    public Page<ContactMessage> list(String q, String status, int page, int size, String sort) {
        ContactStatus st = null;
        if (status != null && !status.isBlank()) {
            try { st = ContactStatus.valueOf(status); } catch (Exception ignored) {}
        }
        String sortKey = (sort == null || sort.isBlank()) ? "createdAt,DESC" : sort;
        String[] parts = sortKey.split(",");
        Sort s = Sort.by(parts[0]);
        if (parts.length > 1 && "DESC".equalsIgnoreCase(parts[1])) s = s.descending();
        Pageable pageable = PageRequest.of(Math.max(page,0), Math.max(size,1), s);
        return repo.search(q, st, pageable);
    }
    @Transactional
    public void replyAndEmail(Integer id, String subject, String replyBody, String adminNote) {
        var c = repo.findById(id).orElseThrow();
        // gửi email
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(c.getEmail());
        msg.setSubject(subject);
        msg.setText(replyBody);
        mailSender.send(msg);
        // cập nhật
        c.setAdminReply(replyBody);
        c.setRepliedAt(LocalDateTime.now());
        c.setStatus(ContactStatus.REPLIED);

        repo.save(c);
    }
    public ContactMessage get(Integer id) {
        return repo.findById(id).orElseThrow();
    }
}
