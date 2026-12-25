package ptit.entity;

import lombok.Data;

import java.util.List;

/** Yêu cầu tiếp nhận Task. */
@Data
public class ClaimTask {

    /** Mã Task. */
    private String taskId;

    /** Tên đăng nhập, duy nhất trong hệ thống. */
    private String userName;

}
