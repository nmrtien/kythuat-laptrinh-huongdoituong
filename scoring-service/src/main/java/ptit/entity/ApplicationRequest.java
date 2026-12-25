package ptit.entity;

import lombok.Data;
import ptit.constant.CreditStatus;
import ptit.constant.RoleGroup;

/** Điều kiện tra cứu hồ sơ và Task. */
@Data
public class ApplicationRequest {

    /** Mã hồ sơ. */
    private String applicationId;

    /** Mã Task. */
    private String taskId;

    /** Tên đăng nhập, duy nhất trong hệ thống. */
    private String userName;

    /** Nhóm quyền. */
    private RoleGroup roleGroup;

    /** Trạng thái. */
    private CreditStatus status;

}
