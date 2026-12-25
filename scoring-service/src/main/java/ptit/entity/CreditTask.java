package ptit.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import ptit.constant.CreditStatus;
import ptit.constant.RoleGroup;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Một bước xử lý hồ sơ, lưu tại collection credit_task.
 * Task giữ bản sao mô hình và câu hỏi để kết quả đã chấm không đổi khi cấu hình thay đổi.
 */
@Data
@Document(collection = "credit_task")
public class CreditTask {

    /** Khóa chính. */
    @Id
    private String id;

    /** Mã hồ sơ. */
    @Field("application_id")
    private String applicationId;

    /** Tên đăng nhập người xử lý; trống nếu Task chưa có người nhận. */
    @Field("assignee")
    private String assignee;

    /** Nhóm quyền. */
    @Field("role_group")
    private RoleGroup roleGroup;

    /** Điểm số, dành sẵn cho việc tính điểm tự động (hiện chưa sử dụng). */
    @Field("score")
    private String score;

    /** Nhận xét, hoặc lý do đóng/phê duyệt/từ chối. */
    @Field("comment")
    private String comment;

    /** Bản sao mô hình, câu hỏi và câu trả lời tại thời điểm xử lý. */
    @Field("models")
    private List<Model> models;

    /** Kết quả tra cứu CIC/CASA. */
    @Field("cicCasaResponse")
    private CicCasaResponse cicCasaResponse;

    /** Thời gian tạo. */
    @Field("create_time")
    private LocalDateTime createTime;

    /** Thời gian cập nhật gần nhất. */
    @Field("update_time")
    private LocalDateTime updateTime;

    /** Trạng thái. */
    @Field("status")
    private CreditStatus status;

    /** Thông tin hồ sơ đi kèm Task. */
    private CreditApplication application;

    /** Mã Task của bước tiếp theo. */
    private String nextTaskId;

    /** Cách kết thúc Task: CLOSED, APPROVED hoặc REJECTED. */
    private CreditStatus completeType;

    /** Thông báo lỗi nghiệp vụ; để trống nếu thành công. */
    private String errorMsg;

}
