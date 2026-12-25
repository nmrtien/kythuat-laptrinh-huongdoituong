package ptit.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ptit.constant.CreditStatus;
import ptit.entity.CreditApplication;
import java.util.List;
import java.util.Set;


/** Truy vấn collection credit_application bằng Spring Data MongoDB. */
public interface CreditApplicationRepository extends MongoRepository<CreditApplication, String> {

    /** Tìm nhiều hồ sơ theo id, hồ sơ mới nhất đứng trước. */
    List<CreditApplication> findAllByIdInOrderByCreateTimeDesc(Set<String> ids);

    /** Lấy tất cả, hồ sơ mới nhất đứng trước. */
    List<CreditApplication> findAllByOrderByCreateTimeDesc();

    /** Tìm theo trạng thái, hồ sơ mới nhất đứng trước. */
    List<CreditApplication> findByStatusOrderByCreateTimeDesc(CreditStatus status);

    /**
     * Tìm hồ sơ của một khách hàng theo giấy tờ và trạng thái,
     * dùng để chặn khởi tạo khi còn hồ sơ đang xử lý.
     */
    List<CreditApplication> findByLegalDocTypeAndLegalDocNumberAndStatus(String legalDocType,
                                                                         String legalDocNumber,
                                                                         String status);

}
