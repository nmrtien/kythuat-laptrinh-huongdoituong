package ptit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi động của notification-service.
 * Service nhận yêu cầu và gửi email, không lưu dữ liệu.
 */
@SpringBootApplication
public class NotificationApplication {

    /** Điểm bắt đầu chương trình: khởi tạo Spring context và mở các cổng của service. */
    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }

}
