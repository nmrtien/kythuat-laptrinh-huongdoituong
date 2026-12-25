package ptit.service;

import ptit.entity.*;

import java.util.List;

/** Khai báo nghiệp vụ hồ sơ và Task. */
public interface IScoring {

    /** Khởi tạo hồ sơ và Task đầu tiên. */
    CreditTask createApplication(CreditApplication application);

    /** Lấy hồ sơ theo khay của người dùng. */
    List<CreditApplication> getApplications(ApplicationRequest request);

    /** Lấy Task của người dùng trên một hồ sơ. */
    CreditTask detailTask(ApplicationRequest request);

    /** Đóng hồ sơ theo mã Task. */
    CreditTask closeApplication(String taskId);

    /** Tiếp nhận Task chưa có người xử lý. */
    CreditTask claimTask(ClaimTask claimTask);

    /** Lấy Task theo mã Task. */
    CreditTask getTask(String taskId);

    /** Hoàn thành Task, chuyển bước hoặc kết thúc hồ sơ. */
    CreditTask completeTask(CreditTask task);

    /** Lấy mô hình theo nhóm quyền. */
    List<Model> getModels(String roleGroup);

    /** Lấy toàn bộ hồ sơ. */
    List<CreditApplication> getAllApplication();

    /** Lấy toàn bộ Task. */
    List<CreditTask> getAllTasks();
}
