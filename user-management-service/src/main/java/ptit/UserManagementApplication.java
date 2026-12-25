package ptit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Lớp khởi động của user-management-service.
 * @EnableFeignClients bật các client REST gọi sang service khác.
 */
@SpringBootApplication
@EnableFeignClients
public class UserManagementApplication {

    /** Điểm bắt đầu chương trình: khởi tạo Spring context và mở các cổng của service. */
    public static void main(String[] args) {
        SpringApplication.run(UserManagementApplication.class, args);
    }

}
