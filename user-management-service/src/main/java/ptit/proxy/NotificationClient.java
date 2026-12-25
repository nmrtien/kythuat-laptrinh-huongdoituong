package ptit.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ptit.entity.Email;

/** API GỌI RA NGOÀI SERVICE (REST qua OpenFeign): notification-service, cổng 8084. */
@FeignClient(name = "notification-service", url = "http://localhost:8084/api/v1/notifications")
public interface NotificationClient {

    /**
     * POST /api/v1/notifications: yêu cầu gửi email.
     * @param request tiêu đề, nội dung và danh sách địa chỉ người nhận
     */
    @PostMapping()
    void sendEmail(@RequestBody Email request);

}
