package ptit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Cấu hình tài liệu OpenAPI/Swagger của service. */
@Configuration
public class OpenApiConfig {

    /**
     * Khai báo tên API và tiền tố đi qua API Gateway.
     * Nhờ tiền tố này, nút "Try it out" trên Swagger UI gọi đúng đường dẫn của Gateway.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server().url("/notifications").description("Route qua Gateway"))
                .info(new Info().title("Notification API").version("1.0"));
    }
}
