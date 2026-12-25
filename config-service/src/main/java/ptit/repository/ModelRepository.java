package ptit.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ptit.entity.Model;

import java.util.List;

/** Truy vấn collection model bằng Spring Data MongoDB. */
public interface ModelRepository extends MongoRepository<Model, String> {

    /** Tìm theo mã mô hình, dùng để kiểm tra trùng. */
    List<Model> findAllByModelCode(String modelCode);

    /** Tìm các mô hình của một nhóm quyền. */
    List<Model> findAllByRoleGroup(String roleGroup);

    /** Lấy tất cả, sắp xếp giảm dần theo tên. */
    List<Model> findAllByOrderByModelNameDesc();

}