package ptit.service;

import ptit.entity.SystemUser;

import java.util.List;
import java.util.Set;

/** Khai báo nghiệp vụ người dùng. */
public interface ISystemUser {

    /**
     * Tạo mới người dùng.
     * @return thông báo THÀNH CÔNG hoặc KHÔNG THÀNH CÔNG kèm lý do
     */
    String create(SystemUser systemUser);

    /**
     * Cập nhật người dùng.
     * @return thông báo THÀNH CÔNG hoặc KHÔNG THÀNH CÔNG kèm lý do
     */
    String update(SystemUser systemUser);

    /** Lấy người dùng theo id. */
    SystemUser detail(String id);

    /** Lấy nhiều người dùng theo tên đăng nhập. */
    List<SystemUser> getUsers(Set<String> userName);

    /** Lấy người dùng theo tên đăng nhập và mật khẩu, dùng khi đăng nhập. */
    SystemUser detail(String username, String password);

    /** Lấy danh sách người dùng. */
    List<SystemUser> list();

}
