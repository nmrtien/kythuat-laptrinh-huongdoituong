package ptit.service;

import ptit.entity.Question;

import java.util.List;
import java.util.Set;

/** Khai báo nghiệp vụ câu hỏi. */
public interface IQuestion {

    /**
     * Tạo mới câu hỏi.
     * @return thông báo kết quả
     */
    String create(Question question);

    /**
     * Cập nhật câu hỏi.
     * @return thông báo kết quả
     */
    String update(Question question);

    /** Lấy chi tiết câu hỏi. */
    Question detail(String id);

    /** Lấy danh sách câu hỏi. */
    List<Question> list();

    /** Lấy câu hỏi chưa thuộc mô hình nào. */
    List<Question> listValid();

    /** Lấy câu hỏi của một mô hình và câu hỏi chưa thuộc mô hình nào. */
    List<Question> listDetail(String modelCode);

    /** Lấy câu hỏi của một mô hình. */
    List<Question> list(String modelCode);

    /** Lấy câu hỏi của nhiều mô hình. */
    List<Question> list(Set<String> modelCode);

    /** Thay danh sách câu hỏi của một mô hình. */
    void updateQuestion(Set<String> questionIds, String modelCode);

}
