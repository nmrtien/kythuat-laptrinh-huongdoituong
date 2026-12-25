package ptit.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ptit.entity.Email;
import ptit.entity.SystemUser;

import java.util.List;

/** API GỌI RA NGOÀI SERVICE (REST qua OpenFeign): user-management-service, cổng 8081. */
@FeignClient(name = "user-management-service", url = "http://localhost:8081/api/v1/users")
public interface UserClient {

    /**
     * POST /api/v1/users/detail: lấy thông tin nhiều người dùng.
     * @param request trường to chứa danh sách tên đăng nhập
     * @return danh sách người dùng tìm thấy
     */
    @PostMapping("/detail")
    List<SystemUser> getUsers(@RequestBody Email request);

}
