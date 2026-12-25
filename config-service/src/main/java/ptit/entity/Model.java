package ptit.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import ptit.constant.RoleGroup;

import java.math.BigDecimal;
import java.util.List;

/**
 * Mô hình chấm điểm, lưu tại collection model.
 * Mỗi mô hình thuộc một nhóm quyền và gồm nhiều câu hỏi.
 */
@Data
@Document(collection = "model")
public class Model {

    /** Khóa chính. */
    @Id
    private String id;

    /** Mã mô hình. */
    @Field("model_code")
    private String modelCode;

    /** Tên mô hình. */
    @Field("model_name")
    private String modelName;

    /** Nhóm quyền. */
    @Field("role_group")
    private RoleGroup roleGroup;

    /** Danh sách câu hỏi thuộc mô hình. */
    private List<Question> questions;
}
