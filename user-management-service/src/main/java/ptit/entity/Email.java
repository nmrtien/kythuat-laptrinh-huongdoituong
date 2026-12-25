package ptit.entity;

import lombok.Data;

import java.util.Set;

/**
 * Yêu cầu gửi email.
 * API /detail dùng lại lớp này: trường to chứa danh sách tên đăng nhập cần tra cứu.
 */
@Data
public class Email {

    /** Tiêu đề email. */
    private String subject;

    /** Nội dung email (HTML). */
    private String content;

    /** Danh sách người nhận. */
    private Set<String> to;

    /** Danh sách đồng gửi, có thể để trống. */
    private Set<String> cc;

}
