package ptit.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ptit.constant.ActiveStatus;
import ptit.entity.SystemUser;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Truy vấn collection system_user bằng Spring Data MongoDB. */
public interface SystemUserRepository extends MongoRepository<SystemUser, String> {

    /** Tìm người dùng khớp tên đăng nhập, mật khẩu và trạng thái. */
    Optional<SystemUser> findByUserNameAndPasswordAndStatus(String username, String password, ActiveStatus status);

    /** Tìm theo tên đăng nhập, dùng để kiểm tra trùng. */
    List<SystemUser> findAllByUserName(String userName);

    /** Lấy tất cả, sắp xếp giảm dần theo tên đăng nhập. */
    List<SystemUser> findAllByOrderByUserNameDesc();

    /** Tìm nhiều người dùng theo danh sách tên đăng nhập. */
    List<SystemUser> findAllByUserNameIn(Set<String> userName);

}