package ptit.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import ptit.constant.CreditStatus;
import ptit.constant.RoleGroup;
import ptit.entity.*;
import ptit.proxy.ConfigClient;
import ptit.proxy.NotificationClient;
import ptit.proxy.UserClient;
import ptit.repository.CreditApplicationRepository;
import ptit.repository.CreditTaskRepository;
import ptit.service.IScoring;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Cài đặt nghiệp vụ hồ sơ tín dụng và Task.
 * Quy trình: RB_RM khởi tạo -> RB_CA thẩm định -> RB_AM phê duyệt hoặc từ chối.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ScoringService implements IScoring {

    /** Truy cập collection credit_application. */
    private final CreditApplicationRepository applicationRepository;

    /** Truy cập collection credit_task. */
    private final CreditTaskRepository taskRepository;

    /** Client gRPC lấy mô hình từ config-service. */
    private final ConfigClient configClient;

    /** Client gọi user-management-service. */
    private final UserClient userClient;

    /** Client gọi notification-service để gửi email. */
    private final NotificationClient notificationClient;


    /**
     * Khởi tạo hồ sơ (CN02): kiểm tra dữ liệu, lưu hồ sơ, gửi email và tạo Task cho RB_RM.
     * @param application thông tin hồ sơ
     * @return Task đầu tiên, hoặc Task chứa errorMsg nếu không hợp lệ
     */
    @Override
    public CreditTask createApplication(CreditApplication application) {
        String result = validateApplication(application);
        if (StringUtils.hasLength(result))
            return buildFailTask(result);
        if (!StringUtils.hasLength(application.getCreateBy()))
            return buildFailTask("KHÔNG THÀNH CÔNG. NGƯỜI KHỞI TẠO HỒ SƠ KHÔNG ĐƯỢC ĐỂ TRỐNG");
        List<CreditApplication> applications = applicationRepository
                .findByLegalDocTypeAndLegalDocNumberAndStatus(application.getLegalDocType(),
                        application.getLegalDocNumber(), CreditStatus.IN_PROGRESS.name());
        if (!CollectionUtils.isEmpty(applications))
            return buildFailTask("KHÔNG THÀNH CÔNG. ĐANG TỒN TẠI HỒ SƠ CỦA KHÁCH HÀNG CHƯA XỬ LÝ XONG, " +
                    "VUI LÒNG HOÀN TẤT HOẶC ĐÓNG CÁC HỒ SƠ CŨ ĐỂ TIẾP TỤC");
        application.setStatus(CreditStatus.IN_PROGRESS);
        CreditApplication applicationSaved = saveApplication(application);
        sendEmail(new HashSet<>(Collections.singleton(application.getCreateBy())),
                "THÔNG BÁO KHỞI TẠO HỒ SƠ THÀNH CÔNG TẠI CREDIT SCORING PLATFORM",
                "Bạn đã khởi tạo hồ sơ thành công với mã hồ sơ: "+application.getId()
                        +". Thông tin khách hàng: "+application.getFullName()+", số Chứng từ pháp lý: "
                        +application.getLegalDocNumber());
        return createNextTask(new CreditTask(), applicationSaved, application.getCreateBy(), CreditStatus.IN_PROGRESS);
    }


    /**
     * Lấy hồ sơ theo khay (CN04).
     * Trạng thái NEW: hồ sơ chưa có người nhận của nhóm quyền.
     * Trạng thái khác: chỉ các hồ sơ người dùng đã tham gia xử lý.
     * @param request nhóm quyền, tên đăng nhập và trạng thái
     * @return danh sách hồ sơ, mới nhất đứng trước
     */
    @Override
    public List<CreditApplication> getApplications(ApplicationRequest request) {
        List<CreditTask> tasks;
        // Khay "Chưa phân công" lấy theo nhóm quyền, các khay khác lấy theo người dùng
        if (CreditStatus.NEW == request.getStatus())
            tasks = taskRepository.findAllByRoleGroupAndAssigneeIsNull(request.getRoleGroup());
        else tasks = taskRepository.findAllByRoleGroupAndAssignee(request.getRoleGroup(), request.getUserName());
        if (CollectionUtils.isEmpty(tasks))
            return Collections.emptyList();
        Set<String> applicationIds = tasks.stream()
                .map(CreditTask::getApplicationId)
                .collect(Collectors.toSet());
        List<CreditApplication> applications = applicationRepository.findAllByIdInOrderByCreateTimeDesc(applicationIds);
        if (CollectionUtils.isEmpty(applications))
            return Collections.emptyList();
        List<CreditApplication> applicationsFinal;
        if (CreditStatus.NEW != request.getStatus())
            applicationsFinal = applications.stream()
                    .filter(application -> application.getStatus() == request.getStatus())
                    .toList();
        else
            applicationsFinal = new ArrayList<>(applications);
        // Gắn mã Task vào hồ sơ để giao diện mở đúng Task
        Map<String, String> latestTaskMap = tasks.stream()
                .collect(Collectors.toMap(CreditTask::getApplicationId, CreditTask::getId, (a, b) -> a));
        return applicationsFinal.stream()
                .peek(application ->
                    application.setLatestTaskId(latestTaskMap.get(application.getId()))
                ).toList();
    }


    /**
     * Đóng hồ sơ theo mã Task.
     * Chưa có API gọi trực tiếp; chức năng đóng hồ sơ hiện đi qua completeTask.
     */
    @Override
    public CreditTask closeApplication(String taskId) {
        CreditTask task = validateTaskAction(taskId, CreditStatus.IN_PROGRESS);
        if (StringUtils.hasLength(task.getErrorMsg()))
            return buildFailTask(task.getErrorMsg());
        CreditApplication application = validateApplicationAction(task.getApplicationId());
        if (StringUtils.hasLength(application.getErrorMsg()))
            return buildFailTask(application.getErrorMsg());
        application.setStatus(CreditStatus.CLOSED);
        CreditApplication applicationSaved = saveApplication(application);
        task.setStatus(CreditStatus.CLOSED);
        task.setApplication(applicationSaved);
        return taskRepository.save(task);
    }


    /**
     * Tiếp nhận hồ sơ (CN06): gán người xử lý, chuyển sang IN_PROGRESS và gửi email.
     * @param claimTask mã Task và tên đăng nhập
     * @return Task đã nhận, hoặc Task chứa errorMsg
     */
    @Override
    public CreditTask claimTask(ClaimTask claimTask) {
        if (claimTask == null || !StringUtils.hasLength(claimTask.getTaskId())
                || !StringUtils.hasLength(claimTask.getUserName()))
            return buildFailTask("KHÔNG THÀNH CÔNG. YÊU CẦU NHẬN VIỆC KHÔNG HỢP LỆ");
        CreditTask task = validateTaskAction(claimTask.getTaskId(), CreditStatus.NEW);
        if (StringUtils.hasLength(task.getErrorMsg()))
            return buildFailTask(task.getErrorMsg());
        // Task đã có người nhận thì không cho nhận lại
        if (StringUtils.hasLength(task.getAssignee()))
            return buildFailTask("KHÔNG THÀNH CÔNG. CÔNG VIỆC ĐANG ĐƯỢC USER KHÁC XỬ LÝ");
        CreditApplication application = validateApplicationActionClaim(task.getApplicationId());
        if (StringUtils.hasLength(application.getErrorMsg()))
            return buildFailTask(application.getErrorMsg());
        application.setStatus(CreditStatus.IN_PROGRESS);
        saveApplication(application);
        task.setAssignee(claimTask.getUserName());
        task.setStatus(CreditStatus.IN_PROGRESS);
        CreditTask taskSaved = taskRepository.save(task);
        sendEmail(new HashSet<>(Collections.singleton(taskSaved.getAssignee())),
                "THÔNG BÁO TIẾP NHẬN CÔNG VIỆC THÀNH CÔNG TẠI CREDIT SCORING PLATFORM",
                "Bạn đã tiếp nhận công việc thành công cho hồ sơ: "+application.getId()
                        +". Thông tin khách hàng: "+application.getFullName()+", số Chứng từ pháp lý: "
                        +application.getLegalDocNumber());
        return taskSaved;
    }


    /**
     * Lấy Task theo mã, kèm thông tin hồ sơ.
     * @return Task, hoặc đối tượng rỗng nếu không tồn tại
     */
    @Override
    public CreditTask getTask(String taskId) {
        CreditTask task = taskRepository.findById(taskId).orElse(new CreditTask());
        if (task.getId() == null)
            return task;
        CreditApplication application = applicationRepository
                .findById(task.getApplicationId()).orElse(new CreditApplication());
        task.setApplication(application);
        return task;
    }


    /**
     * Lấy Task của đúng người dùng và nhóm quyền trên một hồ sơ.
     * @param request mã hồ sơ, tên đăng nhập và nhóm quyền
     * @return Task kèm hồ sơ, hoặc Task chứa errorMsg
     */
    @Override
    public CreditTask detailTask(ApplicationRequest request) {
        CreditTask task = taskRepository
                .findByApplicationIdAndAssigneeAndRoleGroup(request.getApplicationId(), request.getUserName(),
                        request.getRoleGroup());
        if (task == null)
            return buildFailTask("BẠN KHÔNG CÓ CÔNG VIỆC NÀO CỦA HỒ SƠ NÀY");
        CreditApplication application = applicationRepository
                .findById(request.getApplicationId()).orElse(new CreditApplication());
        task.setApplication(application);
        return task;
    }


    /**
     * Hoàn thành Task (CN03, CN05, CN08, CN09).
     * RB_AM hoặc yêu cầu đóng: kết thúc hồ sơ. Trường hợp khác: tạo Task cho bước tiếp theo.
     * @param taskRequest câu trả lời, nhận xét và completeType
     * @return Task đã hoàn thành, hoặc Task chứa errorMsg
     */
    @Override
    public CreditTask completeTask(CreditTask taskRequest) {
        CreditApplication application = validateApplicationAction(taskRequest.getApplicationId());
        String result = application.getErrorMsg();
        if (StringUtils.hasLength(application.getErrorMsg()))
            return buildFailTask(result);
        CreditTask taskSaved = taskRepository.findById(taskRequest.getId()).orElse(null);
        if (taskSaved == null)
            return buildFailTask("KHÔNG THÀNH CÔNG. CÔNG VIỆC KHÔNG TỒN TẠI");
        if (CreditStatus.CLOSED == taskRequest.getCompleteType() && !StringUtils.hasLength(taskRequest.getComment()))
            return buildFailTask("KHÔNG THÀNH CÔNG. LÝ DO ĐÓNG HỒ SƠ KHÔNG ĐƯỢC ĐỂ TRỐNG");
        taskSaved.setComment(taskRequest.getComment());
        // Lưu câu trả lời của người xử lý
        taskSaved.setModels(taskRequest.getModels());
        // Bước RB_CA: lưu kết quả CIC/CASA vào Task hiện tại và Task của RB_RM
        if (RoleGroup.RB_CA == taskSaved.getRoleGroup() && taskRequest.getCicCasaResponse() != null) {
            List<CreditTask> tasks = taskRepository.findAllByApplicationId(application.getId());
            List<CreditTask> rmTasks = tasks.stream()
                    .filter(task -> RoleGroup.RB_RM == task.getRoleGroup())
                    .toList();
            rmTasks.forEach(rmTask -> rmTask.setCicCasaResponse(taskRequest.getCicCasaResponse()));
            taskRepository.saveAll(rmTasks);
            taskSaved.setCicCasaResponse(taskRequest.getCicCasaResponse());
        }
        taskSaved.setStatus(CreditStatus.COMPLETED);
        CreditApplication applicationSaved = application;
        // RB_AM quyết định hoặc yêu cầu đóng: kết thúc hồ sơ
        if (RoleGroup.RB_AM == taskSaved.getRoleGroup() || CreditStatus.CLOSED == taskRequest.getCompleteType()) {
            application.setStatus(taskRequest.getCompleteType());
            applicationSaved = saveApplication(application);
            taskSaved.setApplication(applicationSaved);
            CreditTask lastTask = taskRepository.save(taskSaved);
            String applicationStatus = CreditStatus.CLOSED == application.getStatus() ? "ĐÃ BỊ ĐÓNG với lý do: " + taskSaved.getComment()
                    : CreditStatus.APPROVED == application.getStatus() ? "ĐÃ ĐƯỢC PHÊ DUYỆT với nội dung: " + taskSaved.getComment()
                    : CreditStatus.REJECTED == application.getStatus() ? "ĐÃ BỊ TỪ CHỐI PHÊ DUYỆT với lý do: " + taskSaved.getComment() : "";
            List<CreditTask> tasks = taskRepository.findAllByApplicationId(application.getId());
            List<CreditTask> otherTasks = tasks.stream()
                    .filter(task -> !task.getId().equals(taskRequest.getId()))
                    .toList();
            // Ghi lý do kết thúc vào các Task còn lại để mọi người tham gia đều xem được
            if (!CollectionUtils.isEmpty(otherTasks)) {
                otherTasks.forEach(otherTask -> otherTask.setComment(taskSaved.getComment()));
                taskRepository.saveAll(otherTasks);
            }
            // Thông báo cho tất cả người đã tham gia xử lý
            Set<String> userNames = tasks.stream()
                    .map(CreditTask::getAssignee)
                    .filter(StringUtils::hasLength).collect(Collectors.toSet());
            sendEmail(userNames,
                    "THÔNG BÁO HỒ SƠ ĐÃ ĐƯỢC HOÀN TẤT TẠI CREDIT SCORING PLATFORM",
                    "Hồ sơ với mã: "+application.getId()+". Thông tin khách hàng: "
                            +application.getFullName()+", số Chứng từ pháp lý: "
                            +application.getLegalDocNumber() +" đã hoàn tất. Trạng thái hồ sơ: "+applicationStatus);
            return lastTask;
        }
        if (RoleGroup.RB_RM == taskSaved.getRoleGroup()) {
            application.setStatus(CreditStatus.IN_PROGRESS);
            applicationSaved = saveApplication(application);
        }
        taskSaved.setApplication(applicationSaved);
        CreditTask taskAfterSaved = taskRepository.save(taskSaved);
        // Chưa kết thúc: tạo Task mới, chờ nhóm quyền tiếp theo tiếp nhận
        createNextTask(taskSaved, application, null, CreditStatus.NEW);
        return taskAfterSaved;
    }


    /** Lấy mô hình theo nhóm quyền. Gọi gRPC sang config-service. */
    @Override
    public List<Model> getModels(String roleGroup) {
        if (!StringUtils.hasLength(roleGroup))
            return Collections.emptyList();
        return configClient.getModels(roleGroup);
    }


    /** Lấy toàn bộ hồ sơ. */
    @Override
    public List<CreditApplication> getAllApplication() {
        return applicationRepository.findAll();
    }


    /** Lấy toàn bộ Task. */
    @Override
    public List<CreditTask> getAllTasks() {
        return taskRepository.findAll();
    }


    /**
     * Tạo Task cho nhóm quyền tiếp theo và ghép câu hỏi của bước mới vào kết quả các bước trước.
     * @param task Task vừa hoàn thành (Task rỗng khi mới khởi tạo hồ sơ)
     * @param application hồ sơ đang xử lý
     * @param assignee người xử lý, null nếu chờ tiếp nhận
     * @param status trạng thái ban đầu của Task mới
     * @return Task mới
     */
    private CreditTask createNextTask(CreditTask task, CreditApplication application,
                                      String assignee, CreditStatus status) {
        // Thứ tự xử lý: RB_RM -> RB_CA -> RB_AM
        RoleGroup nextRoleGroup = task.getRoleGroup() == null ? RoleGroup.RB_RM
                : RoleGroup.RB_RM == task.getRoleGroup() ? RoleGroup.RB_CA : RoleGroup.RB_AM;
        LocalDateTime now = LocalDateTime.now();
        List<Model> models = task.getModels() == null ? new ArrayList<>() : task.getModels();
        // API ngoài: gRPC đến config-service để lấy câu hỏi của bước mới
        List<Model> modelsNew = getModels(nextRoleGroup.name());
        models.addAll(modelsNew);
        CreditTask newTask = new CreditTask();
        BeanUtils.copyProperties(task, newTask);
        newTask.setId(null);
        newTask.setAssignee(assignee);
        newTask.setApplicationId(application.getId());
        newTask.setRoleGroup(nextRoleGroup);
        newTask.setModels(models);
        newTask.setCicCasaResponse(task.getCicCasaResponse());
        newTask.setStatus(status);
        newTask.setCreateTime(now);
        newTask.setUpdateTime(now);

        CreditTask newSaved = taskRepository.save(newTask);
        newTask.setNextTaskId(newSaved.getId());
        newTask.setApplication(application);
        return newSaved;
    }


    /** Kiểm tra hồ sơ tồn tại trước khi tiếp nhận. */
    private CreditApplication validateApplicationActionClaim(String applicationId) {
        CreditApplication application = applicationRepository.findById(applicationId).orElse(new CreditApplication());
        if (application.getId() == null) {
            application.setErrorMsg("KHÔNG THÀNH CÔNG. HỒ SƠ KHÔNG TỒN TẠI");
            return application;
        }
        return application;
    }


    /**
     * Kiểm tra hồ sơ tồn tại và đang IN_PROGRESS.
     * @return hồ sơ; errorMsg có giá trị nếu không hợp lệ
     */
    private CreditApplication validateApplicationAction(String applicationId) {
        CreditApplication application = applicationRepository.findById(applicationId).orElse(new CreditApplication());
        if (application.getId() == null) {
            application.setErrorMsg("KHÔNG THÀNH CÔNG. HỒ SƠ KHÔNG TỒN TẠI");
            return application;
        }
        if (CreditStatus.IN_PROGRESS != application.getStatus()) {
            application.setErrorMsg("KHÔNG THÀNH CÔNG. TRẠNG THÁI HỒ SƠ KHÔNG CHO PHÉP THỰC HIỆN YÊU CẦU NÀY");
            return application;
        }
        return application;
    }


    /**
     * Kiểm tra Task tồn tại và đúng trạng thái yêu cầu.
     * @return Task; errorMsg có giá trị nếu không hợp lệ
     */
    private CreditTask validateTaskAction(String taskId, CreditStatus status) {
        CreditTask task = getTask(taskId);
        if (task.getId() == null) {
            task.setErrorMsg("KHÔNG THÀNH CÔNG. TASK KHÔNG TỒN TẠI");
            return task;
        }
        if (status != task.getStatus()) {
            task.setErrorMsg("KHÔNG THÀNH CÔNG. TRẠNG THÁI TASK KHÔNG CHO PHÉP THỰC HIỆN YÊU CẦU NÀY");
            return task;
        }
        return task;
    }


    /** Lưu hồ sơ và cập nhật thời gian tạo, thời gian sửa. */
    private CreditApplication saveApplication(CreditApplication application) {
        LocalDateTime now = LocalDateTime.now();
        if (application.getId() == null)
            application.setCreateTime(now);
        application.setUpdateTime(now);
        return applicationRepository.save(application);
    }


    /**
     * Kiểm tra dữ liệu bắt buộc và định dạng khi khởi tạo hồ sơ.
     * @return thông báo lỗi đầu tiên gặp phải, hoặc null nếu hợp lệ
     */
    private String validateApplication(CreditApplication application) {
        if (application == null)
            return "KHÔNG THÀNH CÔNG. THÔNG TIN HỒ SƠ KHÔNG ĐƯỢC PHÉP NULL";
        if (!StringUtils.hasLength(application.getLegalDocType()))
            return "KHÔNG THÀNH CÔNG. LOẠI CHỨNG TỪ PHÁP LÝ KHÁCH HÀNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(application.getLegalDocNumber()))
            return "KHÔNG THÀNH CÔNG. SỐ CHỨNG TỪ PHÁP LÝ KHÁCH HÀNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        // Số giấy tờ gồm 12 chữ số (CCCD)
        String regexLegalDocNumber = "^\\d{12}$";
        if (!application.getLegalDocNumber().matches(regexLegalDocNumber))
            return "KHÔNG THÀNH CÔNG. ĐỊNH DẠNG SỐ CHỨNG TỪ PHÁP LÝ KHÁCH HÀNG KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(application.getPhone()))
            return "KHÔNG THÀNH CÔNG. SỐ ĐIỆN THOẠI KHÁCH HÀNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        // Số điện thoại gồm 10 số và bắt đầu bằng 0
        String regexPhone = "^0\\d{9}$";
        if (!application.getPhone().matches(regexPhone))
            return "KHÔNG THÀNH CÔNG. ĐỊNH DẠNG SỐ ĐIỆN THOẠI KHÁCH HÀNG KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(application.getEmail()))
            return "KHÔNG THÀNH CÔNG. EMAIL KHÁCH HÀNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        String regexMail = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        if (!application.getEmail().matches(regexMail))
            return "KHÔNG THÀNH CÔNG. ĐỊNH DẠNG EMAIL KHÁCH HÀNG KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(application.getBirthday()))
            return "KHÔNG THÀNH CÔNG. NGÀY SINH KHÁCH HÀNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!isValidBirthday(application.getBirthday()))
            return "KHÔNG THÀNH CÔNG. NGÀY SINH KHÁCH HÀNG KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(application.getLoanPurpose()))
            return "KHÔNG THÀNH CÔNG. MỤC ĐÍCH VAY KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(application.getLoanTerm()))
            return "KHÔNG THÀNH CÔNG. THỜI HẠN VAY KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(application.getId()))
            application.setId(null);
        return null;
    }


    /**
     * Kiểm tra ngày sinh đúng định dạng dd/MM/yyyy, là ngày có thật và ở trong quá khứ.
     * @param birthdayStr chuỗi ngày sinh
     * @return true nếu hợp lệ
     */
    public static boolean isValidBirthday(String birthdayStr) {
        String regexBirthday = "^\\d{2}/\\d{2}/\\d{4}$";
        if (birthdayStr == null || !birthdayStr.matches(regexBirthday)) {
            return false;
        }
        // Chế độ STRICT loại các ngày không có thật, ví dụ 31/02
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);
        try {
            LocalDate birthday = LocalDate.parse(birthdayStr, formatter);
            LocalDate today = LocalDate.now();
            return birthday.isBefore(today);
        } catch (DateTimeParseException e) {
            return false;
        }
    }


    /** Ghi log và tạo Task chỉ chứa thông báo lỗi để trả về cho người gọi. */
    private CreditTask buildFailTask(String errorMsg) {
        log.error(errorMsg);
        CreditTask creditTask = new CreditTask();
        creditTask.setErrorMsg(errorMsg);
        return creditTask;
    }


    /**
     * Gửi email theo tên đăng nhập.
     * Gọi hai API ngoài service: user-management-service để lấy địa chỉ email,
     * sau đó notification-service để gửi.
     * @param userNames danh sách tên đăng nhập
     * @param subject tiêu đề
     * @param content nội dung
     */
    private void sendEmail(Set<String> userNames, String subject, String content) {
        Email email = new Email();
        email.setTo(userNames);
        // API ngoài: POST http://localhost:8081/api/v1/users/detail
        List<SystemUser> users = userClient.getUsers(email);
        if (CollectionUtils.isEmpty(users)) {
            log.info("get users with response is empty");
            return;
        }
        Set<String> to = users.stream()
                .map(SystemUser::getEmail)
                .collect(Collectors.toSet());
        email.setTo(to);
        email.setSubject(subject);
        email.setContent(content);
        // API ngoài: POST http://localhost:8084/api/v1/notifications
        notificationClient.sendEmail(email);
    }

}
