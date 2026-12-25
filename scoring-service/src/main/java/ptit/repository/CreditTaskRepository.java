package ptit.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ptit.constant.RoleGroup;
import ptit.entity.CreditTask;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Truy vấn collection credit_task bằng Spring Data MongoDB. */
public interface CreditTaskRepository extends MongoRepository<CreditTask, String> {

    /** Lấy các Task của một hồ sơ. */
    List<CreditTask> findAllByApplicationId(String applicationId);

    /** Lấy các Task của nhiều hồ sơ. */
    List<CreditTask> findAllByApplicationIdIn(Set<String> applicationIds);

    /** Lấy các Task chưa có người nhận của một nhóm quyền. */
    List<CreditTask> findAllByRoleGroupAndAssigneeIsNull(RoleGroup roleGroup);

    /** Lấy các Task của một người dùng trong nhóm quyền. */
    List<CreditTask> findAllByRoleGroupAndAssignee(RoleGroup roleGroup, String assignee);

    /** Lấy các Task của một người dùng. */
    List<CreditTask> findAllByAssignee(String assignee);

    /** Tìm Task của một người dùng trên một hồ sơ. */
    CreditTask findByApplicationIdAndAssigneeAndRoleGroup(String applicationId, String assignee, RoleGroup roleGroup);

}