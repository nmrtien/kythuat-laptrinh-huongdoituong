package ptit.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import ptit.constant.ActiveStatus;
import ptit.entity.SystemUser;
import ptit.proxy.NotificationClient;
import ptit.repository.SystemUserRepository;
import ptit.service.ISystemUser;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

import ptit.entity.Email;

/** Cài đặt nghiệp vụ người dùng: đăng nhập, thêm mới, cập nhật và tra cứu. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemUserService implements ISystemUser {

    /** Truy cập collection system_user. */
    private final SystemUserRepository systemUserRepository;
    /** Client gọi notification-service để gửi email. */
    private final NotificationClient notificationClient;


    /**
     * Tạo người dùng: kiểm tra dữ liệu, kiểm tra trùng tên đăng nhập,
     * sinh mật khẩu, gửi email tài khoản rồi lưu.
     * @param systemUser thông tin người dùng
     * @return thông báo kết quả
     */
    @Override
    public String create(SystemUser systemUser) {
        String result = validateSystemUser(systemUser);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        List<SystemUser> systemUsers = systemUserRepository.findAllByUserName(systemUser.getUserName());
        if (!CollectionUtils.isEmpty(systemUsers))
            return "KHÔNG THÀNH CÔNG. USER ĐÃ TỒN TẠI";
        systemUser.setId(null);
        // Mật khẩu do hệ thống sinh, không nhận từ phía người gọi
        systemUser.setPassword(getNewPassword());
        sendEmail(systemUser);
        return saveSystemUser(systemUser);
    }


    /**
     * Cập nhật người dùng. Tên đăng nhập và mật khẩu luôn giữ theo dữ liệu đã lưu.
     * @param systemUser thông tin mới, bắt buộc có id
     * @return thông báo kết quả
     */
    @Override
    public String update(SystemUser systemUser) {
        String result = validateSystemUser(systemUser);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        if (!StringUtils.hasLength(systemUser.getId()))
            return "KHÔNG THÀNH CÔNG. THÔNG TIN ID KHÔNG HỢP LỆ";
        SystemUser systemUserSaved = systemUserRepository.findById(systemUser.getId()).orElse(null);
        if (systemUserSaved == null) {
            result = "KHÔNG THÀNH CÔNG. USER KHÔNG TỒN TẠI";
            log.error(result);
            return result;
        }
        // Không cho phép đổi tên đăng nhập và mật khẩu qua chức năng cập nhật
        systemUser.setUserName(systemUserSaved.getUserName());
        systemUser.setPassword(systemUserSaved.getPassword());
        return saveSystemUser(systemUser);
    }


    /** Lấy người dùng theo id; trả đối tượng rỗng nếu không tồn tại. */
    @Override
    public SystemUser detail(String id) {
        return systemUserRepository.findById(id).orElse(new SystemUser());
    }


    /** Lấy nhiều người dùng theo danh sách tên đăng nhập. */
    @Override
    public List<SystemUser> getUsers(Set<String> userNames) {
        return systemUserRepository.findAllByUserNameIn(userNames);
    }


    /**
     * Kiểm tra đăng nhập: khớp tên, mật khẩu và tài khoản đang hoạt động.
     * @return người dùng, hoặc đối tượng rỗng nếu không khớp
     */
    @Override
    public SystemUser detail(String username, String password) {
        return systemUserRepository.findByUserNameAndPasswordAndStatus(username, password, ActiveStatus.A)
                .orElse(new SystemUser());
    }


    /** Lấy danh sách người dùng. */
    @Override
    public List<SystemUser> list() {
        return systemUserRepository.findAllByOrderByUserNameDesc();
    }


    /** Lưu người dùng vào MongoDB và trả về thông báo thành công. */
    private String saveSystemUser(SystemUser systemUser) {
        systemUserRepository.save(systemUser);
        String result = "THÀNH CÔNG";
        log.info(result);
        return result;
    }


    /**
     * Kiểm tra dữ liệu bắt buộc và định dạng các trường.
     * @return thông báo lỗi đầu tiên gặp phải, hoặc null nếu hợp lệ
     */
    private String validateSystemUser(SystemUser systemUser) {
        if (systemUser == null)
            return "KHÔNG THÀNH CÔNG. THÔNG TIN NGƯỜI DÙNG KHÔNG ĐƯỢC PHÉP NULL";
        String userName = systemUser.getUserName();
        if (!StringUtils.hasLength(userName))
            return "KHÔNG THÀNH CÔNG. MÃ NGƯỜI DÙNG KHÔNG ĐƯỢC ĐỂ TRỐNG";
        // Tên đăng nhập chỉ gồm chữ và số, tối thiểu 4 ký tự
        String regex = "^[a-zA-Z0-9]{4,}$";
        if (!userName.matches(regex))
            return "KHÔNG THÀNH CÔNG. MÃ NGƯỜI DÙNG KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(systemUser.getFullName()))
            return "KHÔNG THÀNH CÔNG. HỌ VÀ TÊN KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(systemUser.getPhone()))
            return "KHÔNG THÀNH CÔNG. SỐ ĐIỆN THOẠI KHÔNG ĐƯỢC ĐỂ TRỐNG";
        // Số điện thoại gồm 10 số và bắt đầu bằng 0
        String regexPhone = "^0\\d{9}$";
        if (!systemUser.getPhone().matches(regexPhone))
            return "KHÔNG THÀNH CÔNG. ĐỊNH DẠNG SỐ ĐIỆN THOẠI KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(systemUser.getEmail()))
            return "KHÔNG THÀNH CÔNG. EMAIL KHÔNG ĐƯỢC ĐỂ TRỐNG";
        String regexMail = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        if (!systemUser.getEmail().matches(regexMail))
            return "KHÔNG THÀNH CÔNG. ĐỊNH DẠNG EMAIL KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(systemUser.getBirthday()))
            return "KHÔNG THÀNH CÔNG. NGÀY SINH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!isValidBirthday(systemUser.getBirthday()))
            return "KHÔNG THÀNH CÔNG. NGÀY SINH KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(systemUser.getPosition()))
            return "KHÔNG THÀNH CÔNG. CHỨC VỤ KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (systemUser.getRoleGroup() == null)
            return "KHÔNG THÀNH CÔNG. NHÓM QUYỀN KHÔNG HỢP LỆ";
        if (!StringUtils.hasLength(systemUser.getId()))
            systemUser.setId(null);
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


    /** Sinh mật khẩu: 8 ký tự đầu của UUID và 3 chữ số ngẫu nhiên. */
    private String getNewPassword() {
        String uuid = UUID.randomUUID().toString();
        Random random = new Random();
        int randomNumber = random.nextInt(900) + 100;
        return uuid.split("-")[0] + randomNumber;
    }


    /**
     * Gửi thông tin tài khoản cho người dùng mới.
     * Gọi API ngoài service: notification-service.
     */
    private void sendEmail(SystemUser systemUser) {
        Email email = new Email();
        email.setSubject("THÔNG BÁO TẠO TÀI KHOẢN THÀNH CÔNG TẠI CREDIT SCORING PLATFORM");
        email.setContent("Chúc mừng bạn đã tạo thành công tài khoản tại CSP. " +
                "Vui lòng không cung cấp thông tin cho bất kỳ ai. UserName: "+systemUser.getUserName()
                +". Password: "+systemUser.getPassword());
        email.setTo(new HashSet<>(Collections.singleton(systemUser.getEmail())));
        // API ngoài: POST http://localhost:8084/api/v1/notifications
        notificationClient.sendEmail(email);
    }
}
