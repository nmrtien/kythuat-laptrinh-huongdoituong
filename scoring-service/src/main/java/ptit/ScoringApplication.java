package ptit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Lớp khởi động của scoring-service.
 * Service nghiệp vụ chính; @EnableFeignClients bật các client REST gọi sang service khác.
 */
@SpringBootApplication
@EnableFeignClients
public class ScoringApplication {

    /** Điểm bắt đầu chương trình: khởi tạo Spring context và mở các cổng của service. */
    public static void main(String[] args) {
        SpringApplication.run(ScoringApplication.class, args);
    }

}
