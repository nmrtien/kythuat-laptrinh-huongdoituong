package ptit.entity;

import lombok.Data;

/** Câu hỏi chấm điểm. */
@Data
public class Question {

    /** Khóa chính. */
    private String id;

    /** Mã câu hỏi. */
    private String questionCode;

    /** Nội dung câu hỏi. */
    private String questionName;

    /** Mã mô hình. */
    private String modelCode;

    /** Câu trả lời do người xử lý nhập. */
    private String questionAnswer;
}
