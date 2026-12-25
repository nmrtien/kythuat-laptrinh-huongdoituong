package ptit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi động của config-service.
 * Service quản lý câu hỏi, mô hình chấm điểm và mở thêm cổng gRPC.
 */
@SpringBootApplication
public class ConfigApplication {

    /** Điểm bắt đầu chương trình: khởi tạo Spring context và mở các cổng của service. */
    public static void main(String[] args) {
        SpringApplication.run(ConfigApplication.class, args);
    }

}
