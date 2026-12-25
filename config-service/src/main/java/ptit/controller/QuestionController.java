package ptit.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ptit.entity.Question;
import ptit.service.IQuestion;

import java.util.List;

/** REST API quản lý câu hỏi chấm điểm (CN12). */
@RestController
@RequestMapping("/api/v1/configs/questions")
@RequiredArgsConstructor
public class QuestionController {

    /** Nghiệp vụ câu hỏi. */
    private final IQuestion questionService;


    /**
     * Tạo mới câu hỏi.
     * @param question mã và nội dung câu hỏi
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Question question) {
        try {
            String response = questionService.create(question);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Cập nhật nội dung câu hỏi.
     * @param question thông tin mới, bắt buộc có id
     * @return HTTP 200 nếu thành công, 400 nếu dữ liệu không hợp lệ, 500 nếu lỗi hệ thống
     */
    @PutMapping
    public ResponseEntity<Object> update(@RequestBody Question question) {
        try {
            String response = questionService.update(question);
            if (response.contains("KHÔNG THÀNH CÔNG"))
                return ResponseEntity.badRequest().body(response);

            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }


    /**
     * Lấy chi tiết câu hỏi theo id.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> detail(@PathVariable String id) {
        try {
            Question response = questionService.detail(id);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy danh sách câu hỏi.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping()
    public ResponseEntity<Object> list() {
        try {
            List<Question> response = questionService.list();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy các câu hỏi chưa thuộc mô hình nào, dùng khi tạo mô hình.
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/valid")
    public ResponseEntity<Object> listValid() {
        try {
            List<Question> response = questionService.listValid();
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    /**
     * Lấy câu hỏi của một mô hình và các câu hỏi chưa thuộc mô hình nào, dùng khi sửa mô hình.
     * @param modelCode mã mô hình
     * @return HTTP 200 kèm kết quả, 500 nếu lỗi hệ thống
     */
    @GetMapping("/detail/{modelCode}")
    public ResponseEntity<Object> listDetail(@PathVariable String modelCode) {
        try {
            List<Question> response = questionService.listDetail(modelCode);
            return ResponseEntity.ok().body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

}
