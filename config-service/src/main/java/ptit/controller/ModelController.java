package ptit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ptit.entity.Model;
import ptit.service.IModel;

import java.util.List;

/** REST API quản lý mô hình chấm điểm (CN11, CN13). */
@RestController
@RequestMapping("/api/v1/configs/models")
@RequiredArgsConstructor
public class ModelController {

    /** Nghiệp vụ mô hình chấm điểm. */
    private final IModel modelService;


    /**
     * Tạo mới mô hình (CN13).
     * @param model mô hình kèm danh sách câu hỏi
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Model model) {
        try {
            String response = modelService.create(model);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Cập nhật mô hình, nhóm quyền và danh sách câu hỏi (CN11, CN13).
     * @param model thông tin mới, bắt buộc có id
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PutMapping
    public ResponseEntity<Object> update(@RequestBody Model model) {
        try {
            String response = modelService.update(model);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy chi tiết mô hình kèm câu hỏi.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> detail(@PathVariable String id) {
        try {
            Model response = modelService.detail(id);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy danh sách mô hình.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping()
    public ResponseEntity<Object> list() {
        try {
            List<Model> response = modelService.list();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

}
