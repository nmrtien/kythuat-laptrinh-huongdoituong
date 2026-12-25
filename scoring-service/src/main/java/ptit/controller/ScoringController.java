package ptit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ptit.entity.*;
import ptit.service.ICicCasa;
import ptit.service.IScoring;

import java.util.List;

/** REST API hồ sơ tín dụng, Task và CIC/CASA (CN02 - CN09). */
@RestController
@RequestMapping("/api/v1/scoring")
@RequiredArgsConstructor
public class ScoringController {

    /** Nghiệp vụ hồ sơ và Task. */
    private final IScoring scoringService;

    /** Nghiệp vụ tra cứu CIC/CASA. */
    private final ICicCasa cicCasaService;


    /**
     * Khởi tạo hồ sơ (CN02).
     * @param application thông tin khách hàng, khoản vay và người khởi tạo
     * @return HTTP 200 (lỗi nghiệp vụ nằm trong errorMsg), 500 nếu lỗi hệ thống
     */
    @PostMapping
    public ResponseEntity<Object> createApplication(@RequestBody CreditApplication application) {
        try {
            CreditTask response = scoringService.createApplication(application);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Tiếp nhận hồ sơ chưa phân công (CN06).
     * @param claimTask mã Task và tên đăng nhập người nhận
     * @return HTTP 200 (lỗi nghiệp vụ nằm trong errorMsg), 500 nếu lỗi hệ thống
     */
    @PostMapping("/tasks/claim")
    public ResponseEntity<Object> claimTask(@RequestBody ClaimTask claimTask) {
        try {
            CreditTask response = scoringService.claimTask(claimTask);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy danh sách hồ sơ theo khay (CN04).
     * @param request nhóm quyền, tên đăng nhập và trạng thái cần xem
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @PostMapping("/applications/search")
    public ResponseEntity<Object> getApplications(@RequestBody ApplicationRequest request) {
        try {
            List<CreditApplication> response = scoringService.getApplications(request);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy Task của người dùng trên một hồ sơ (CN04).
     * @param request mã hồ sơ, tên đăng nhập và nhóm quyền
     * @return HTTP 200 (lỗi nghiệp vụ nằm trong errorMsg), 500 nếu lỗi hệ thống
     */
    @PostMapping("/tasks/detail")
    public ResponseEntity<Object> detailTask(@RequestBody ApplicationRequest request) {
        try {
            CreditTask response = scoringService.detailTask(request);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Hoàn thành, đóng, phê duyệt hoặc từ chối (CN03, CN05, CN08, CN09).
     * @param creditTask câu trả lời, nhận xét và completeType
     * @return HTTP 200 (lỗi nghiệp vụ nằm trong errorMsg), 500 nếu lỗi hệ thống
     */
    @PostMapping("/tasks/complete")
    public ResponseEntity<Object> completeTask(@RequestBody CreditTask creditTask) {
        try {
            CreditTask response = scoringService.completeTask(creditTask);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Tra cứu CIC/CASA, dữ liệu mô phỏng (CN07).
     * @param request số giấy tờ, CIF hoặc mã hồ sơ
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @PostMapping("/tasks/cic-casa")
    public ResponseEntity<Object> getCicCasaInfo(@RequestBody CicCasaFetchRequest request) {
        try {
            CicCasaResponse response = cicCasaService.fetchCicCasa(request);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy chi tiết Task theo mã Task.
     * @param id mã Task
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/{id}/tasks")
    public ResponseEntity<Object> detailTask(@PathVariable String id) {
        try {
            CreditTask response = scoringService.getTask(id);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy toàn bộ hồ sơ.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/applications")
    public ResponseEntity<Object> getApplications() {
        try {
            List<CreditApplication> response = scoringService.getAllApplication();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy toàn bộ Task.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/tasks")
    public ResponseEntity<Object> getAllTasks() {
        try {
            List<CreditTask> response = scoringService.getAllTasks();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy mô hình và câu hỏi theo nhóm quyền.
     * @param roleGroup nhóm quyền
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/{roleGroup}/models")
    public ResponseEntity<Object> models(@PathVariable String roleGroup) {
        try {
            List<Model> response = scoringService.getModels(roleGroup);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

}
