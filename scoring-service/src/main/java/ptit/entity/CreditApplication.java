package ptit.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import ptit.constant.CreditStatus;

import java.time.LocalDateTime;

/**
 * Hồ sơ tín dụng, lưu tại collection credit_application.
 * Gồm thông tin khách hàng, vợ/chồng, khoản vay và trạng thái.
 */
@Data
@Document(collection = "credit_application")
public class CreditApplication {

    /** Khóa chính. */
    @Id
    private String id;

    /** Mã khách hàng (CIF). */
    @Field("cif")
    private String cif;

    /** Loại giấy tờ pháp lý. */
    @Field("legal_doc_type")
    private String legalDocType;

    /** Số giấy tờ pháp lý. */
    @Field("legal_doc_number")
    private String legalDocNumber;

    /** Họ và tên. */
    @Field("full_name")
    private String fullName;

    /** Ngày sinh, định dạng dd/MM/yyyy. */
    @Field("birthday")
    private String birthday;

    /** Địa chỉ. */
    @Field("address")
    private String address;

    /** Số điện thoại: 10 số, bắt đầu bằng 0. */
    @Field("phone")
    private String phone;

    /** Địa chỉ email. */
    @Field("email")
    private String email;

    /** CIF của vợ/chồng. */
    @Field("spouse_cif")
    private String spouseCif;

    /** Loại giấy tờ của vợ/chồng. */
    @Field("spouse_legal_doc_type")
    private String spouseLegalDocType;

    /** Số giấy tờ của vợ/chồng. */
    @Field("spouse_legal_doc_number")
    private String spouseLegalDocNumber;

    /** Họ tên vợ/chồng. */
    @Field("spouse_full_name")
    private String spouseFullName;

    /** Số điện thoại vợ/chồng. */
    @Field("spouse_phone")
    private String spousePhone;

    /** Email vợ/chồng. */
    @Field("spouse_email")
    private String spouseEmail;

    /** Mục đích vay. */
    @Field("loan_purpose")
    private String loanPurpose;

    /** Thời hạn vay. */
    @Field("loan_term")
    private String loanTerm;

    /** Thời gian tạo. */
    @Field("create_time")
    private LocalDateTime createTime;

    /** Thời gian cập nhật gần nhất. */
    @Field("update_time")
    private LocalDateTime updateTime;

    /** Tên đăng nhập người khởi tạo. */
    @Field("create_by")
    private String createBy;

    /** Trạng thái. */
    @Field("status")
    private CreditStatus status;

    /** Mã Task mà người dùng thao tác trên hồ sơ, gán khi trả danh sách. */
    private String latestTaskId;

    /** Thông báo lỗi nghiệp vụ; để trống nếu thành công. */
    private String errorMsg;

}
