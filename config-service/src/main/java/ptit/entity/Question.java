package ptit.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;

/** Câu hỏi chấm điểm, lưu tại collection question. */
@Data
@Document(collection = "question")
public class Question {

    /** Khóa chính. */
    @Id
    private String id;

    /** Mã câu hỏi. */
    @Field("question_code")
    private String questionCode;

    /** Nội dung câu hỏi. */
    @Field("question_name")
    private String questionName;

    /** Mã mô hình chứa câu hỏi; trống nếu chưa thuộc mô hình nào. */
    @Field("model_code")
    private String modelCode;

    /** Câu trả lời do người xử lý nhập. */
    private String questionAnswer;
}
