package ptit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi động của API Gateway.
 * Gateway là điểm vào duy nhất của Frontend; các tuyến đường khai báo trong application.yml.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /** Điểm bắt đầu chương trình: khởi tạo Spring context và mở các cổng của service. */
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

}
