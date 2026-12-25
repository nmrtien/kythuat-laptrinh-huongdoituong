package ptit.constant;

/**
 * Trạng thái của hồ sơ và Task.
 * NEW: chờ tiếp nhận; IN_PROGRESS: đang xử lý; COMPLETED: Task đã hoàn thành;
 * CLOSED: hồ sơ bị đóng; APPROVED: được phê duyệt; REJECTED: bị từ chối.
 */
public enum CreditStatus {

    NEW, IN_PROGRESS, COMPLETED, CLOSED, APPROVED, REJECTED;

}
