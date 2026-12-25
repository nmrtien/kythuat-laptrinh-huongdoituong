package ptit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ptit.entity.Email;
import ptit.entity.SystemUser;
import ptit.service.ISystemUser;

import java.util.List;

/** REST API quản lý người dùng và đăng nhập (CN01, CN10, CN11). */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserManagementController {

    /** Nghiệp vụ người dùng. */
    private final ISystemUser systemUserService;


    /**
     * Tạo mới người dùng (CN10).
     * @param systemUser thông tin người dùng, không cần gửi mật khẩu
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody SystemUser systemUser) {
        try {
            String response = systemUserService.create(systemUser);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Cập nhật người dùng, nhóm quyền và trạng thái (CN10, CN11).
     * @param systemUser thông tin mới, bắt buộc có id
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PutMapping
    public ResponseEntity<Object> update(@RequestBody SystemUser systemUser) {
        try {
            String response = systemUserService.update(systemUser);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy chi tiết người dùng theo id.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> detail(@PathVariable String id) {
        try {
            SystemUser response = systemUserService.detail(id);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy danh sách người dùng.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping()
    public ResponseEntity<Object> list() {
        try {
            List<SystemUser> response = systemUserService.list();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy thông tin nhiều người dùng theo tên đăng nhập.
     * API nội bộ, scoring-service gọi để tìm email người nhận.
     * @param request danh sách tên đăng nhập nằm trong trường to
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @PostMapping("/detail")
    public ResponseEntity<Object> getUsers(@RequestBody Email request) {
        try {
            List<SystemUser> response = systemUserService.getUsers(request.getTo());
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Đăng nhập (CN01).
     * @param systemUser chứa userName và password
     * @return thông tin người dùng, hoặc đối tượng rỗng nếu sai thông tin hay tài khoản bị khóa
     */
    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody SystemUser systemUser) {
        try {
            SystemUser response = systemUserService.detail(systemUser.getUserName(), systemUser.getPassword());
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }

}
