package ptit.entity;

import lombok.Data;
import ptit.constant.RoleGroup;

import java.util.List;

/** Mô hình chấm điểm, gồm nhiều câu hỏi và thuộc về một nhóm quyền. */
@Data
public class Model {

    /** Khóa chính. */
    private String id;

    /** Mã mô hình. */
    private String modelCode;

    /** Tên mô hình. */
    private String modelName;

    /** Nhóm quyền. */
    private RoleGroup roleGroup;

    /** Danh sách câu hỏi thuộc mô hình. */
    private List<Question> questions;
}
