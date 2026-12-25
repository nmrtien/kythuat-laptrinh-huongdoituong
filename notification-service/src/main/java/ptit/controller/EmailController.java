package ptit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ptit.entity.Email;
import ptit.service.IEmail;

import java.util.List;

/** REST API gửi thông báo (CN14), được các service khác gọi. */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class EmailController {

    /** Nghiệp vụ gửi email. */
    private final IEmail emailService;


    /**
     * Gửi email.
     * @param email tiêu đề, nội dung và người nhận
     * @return HTTP 200 nếu đã tiếp nhận, 500 nếu lỗi hệ thống
     */
    @PostMapping
    public ResponseEntity<Object> sendEmail(@RequestBody Email email) {
        try {
            emailService.sendEmail(email);
            return ResponseEntity.ok().body(null);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }

}
