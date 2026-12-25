package ptit.service;

import ptit.entity.Model;

import java.util.List;

/** Khai báo nghiệp vụ mô hình chấm điểm. */
public interface IModel {

    /**
     * Tạo mới mô hình.
     * @return thông báo kết quả
     */
    String create(Model model);

    /**
     * Cập nhật mô hình.
     * @return thông báo kết quả
     */
    String update(Model model);

    /** Lấy chi tiết mô hình kèm câu hỏi. */
    Model detail(String id);

    /** Lấy danh sách mô hình. */
    List<Model> list();

    /** Lấy mô hình kèm câu hỏi theo nhóm quyền. */
    List<Model> list(String roleGroup);

}
