package ptit.entity;

import lombok.Data;
import ptit.constant.ActiveStatus;
import ptit.constant.RoleGroup;

/** Thông tin người dùng nhận về từ user-management-service. */
@Data
public class SystemUser {

    /** Khóa chính. */
    private String id;

    /** Tên đăng nhập, duy nhất trong hệ thống. */
    private String userName;

    /** Mật khẩu đăng nhập. */
    private String password;

    /** Họ và tên. */
    private String fullName;

    /** Địa chỉ email. */
    private String email;

    /** Số điện thoại: 10 số, bắt đầu bằng 0. */
    private String phone;

    /** Ngày sinh, định dạng dd/MM/yyyy. */
    private String birthday;

    /** Chức vụ. */
    private String position;

    /** Nhóm quyền. */
    private RoleGroup roleGroup;

    /** Trạng thái. */
    private ActiveStatus status;
}
