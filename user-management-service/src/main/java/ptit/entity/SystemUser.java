package ptit.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import ptit.constant.ActiveStatus;
import ptit.constant.RoleGroup;

/** Người dùng của hệ thống, lưu tại collection system_user. */
@Data
@Document(collection = "system_user")
public class SystemUser {

    /** Khóa chính. */
    @Id
    private String id;

    /** Tên đăng nhập, duy nhất trong hệ thống. */
    @Field("user_name")
    private String userName;

    /** Mật khẩu đăng nhập. */
    @Field("user_password")
    private String password;

    /** Họ và tên. */
    @Field("full_name")
    private String fullName;

    /** Địa chỉ email. */
    @Field("email")
    private String email;

    /** Số điện thoại: 10 số, bắt đầu bằng 0. */
    @Field("phone")
    private String phone;

    /** Ngày sinh, định dạng dd/MM/yyyy. */
    @Field("birthday")
    private String birthday;

    /** Chức vụ. */
    @Field("position")
    private String position;

    /** Nhóm quyền. */
    @Field("role_group")
    private RoleGroup roleGroup;

    /** Trạng thái. */
    @Field("status")
    private ActiveStatus status;
}
