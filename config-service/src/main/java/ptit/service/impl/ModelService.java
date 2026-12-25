package ptit.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import ptit.entity.Model;
import ptit.entity.Question;
import ptit.repository.ModelRepository;
import ptit.service.IModel;
import ptit.service.IQuestion;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Cài đặt nghiệp vụ mô hình chấm điểm. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelService implements IModel {

    /** Truy cập collection model. */
    private final ModelRepository modelRepository;

    /** Nghiệp vụ câu hỏi. */
    private final IQuestion questionService;

    /**
     * Tạo mô hình: kiểm tra dữ liệu, kiểm tra trùng mã rồi lưu cùng danh sách câu hỏi.
     * @param model mô hình cần tạo
     * @return thông báo kết quả
     */
    @Override
    public String create(Model model) {
        String result = validateModel(model);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        List<Model> models = modelRepository.findAllByModelCode(model.getModelCode());
        if (!CollectionUtils.isEmpty(models))
            return "KHÔNG THÀNH CÔNG. MÃ MÔ HÌNH ĐÃ TỒN TẠI";
        model.setId(null);
        return saveModel(model);
    }


    /**
     * Cập nhật mô hình. Mã mô hình luôn giữ theo dữ liệu đã lưu.
     * @param model thông tin mới, bắt buộc có id
     * @return thông báo kết quả
     */
    @Override
    public String update(Model model) {
        String result = validateModel(model);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        if (!StringUtils.hasLength(model.getId()))
            return "KHÔNG THÀNH CÔNG. THÔNG TIN ID KHÔNG HỢP LỆ";
        Model modelSaved = modelRepository.findById(model.getId()).orElse(null);
        if (modelSaved == null) {
            result = "KHÔNG THÀNH CÔNG. MÃ ID KHÔNG TỒN TẠI";
            log.error(result);
            return result;
        }
        // Không cho phép đổi mã mô hình
        model.setModelCode(modelSaved.getModelCode());
        return saveModel(model);
    }


    /**
     * Lấy mô hình theo id kèm các câu hỏi đang thuộc mô hình.
     * @return mô hình, hoặc đối tượng rỗng nếu không tồn tại
     */
    @Override
    public Model detail(String id) {
        Model model = modelRepository.findById(id).orElse(new Model());
        String modelCode = model.getModelCode();
        if (model.getId() == null || !StringUtils.hasLength(modelCode))
            return model;
        List<Question> questions = questionService.list(modelCode);
        model.setQuestions(questions);
        return model;
    }


    /** Lấy danh sách mô hình để hiển thị. */
    @Override
    public List<Model> list() {
        return modelRepository.findAllByOrderByModelNameDesc();
    }


    /**
     * Lấy mô hình kèm câu hỏi theo nhóm quyền, được gRPC server gọi.
     * @param roleGroup nhóm quyền
     * @return danh sách mô hình đã ghép câu hỏi
     */
    @Override
    public List<Model> list(String roleGroup) {
        List<Model> models = modelRepository.findAllByRoleGroup(roleGroup);
        if (CollectionUtils.isEmpty(models))
            return models;
        Set<String> modelCodes = models.stream()
                .map(Model::getModelCode)
                .collect(Collectors.toSet());
        // Lấy câu hỏi của mọi mô hình trong một truy vấn, tránh truy vấn lặp từng mô hình
        List<Question> questions = questionService.list(modelCodes);
        if (CollectionUtils.isEmpty(questions))
            return models;
        // Gom câu hỏi theo mã mô hình để ghép vào từng mô hình
        Map<String, List<Question>> map = questions.stream()
                .collect(Collectors.groupingBy(Question::getModelCode));
        for (Model model : models) {
            model.setQuestions(map.get(model.getModelCode()));
        }
        return models;
    }


    /** Lưu mô hình và gắn các câu hỏi được chọn với mã mô hình. */
    private String saveModel(Model model) {
        modelRepository.save(model);
        List<Question> questions = model.getQuestions();
        Set<String> questionIds = questions.stream()
                .map(Question::getId)
                .filter(StringUtils::hasLength)
                .collect(Collectors.toSet());
        questionService.updateQuestion(questionIds, model.getModelCode());
        String result = "THÀNH CÔNG";
        log.info(result);
        return result;
    }


    /**
     * Kiểm tra mã, tên, nhóm quyền và danh sách câu hỏi.
     * @return thông báo lỗi đầu tiên gặp phải, hoặc null nếu hợp lệ
     */
    private String validateModel(Model model) {
        if (model == null)
            return "KHÔNG THÀNH CÔNG. THÔNG TIN MÔ HÌNH KHÔNG ĐƯỢC PHÉP NULL";
        if (!StringUtils.hasLength(model.getModelCode()))
            return "KHÔNG THÀNH CÔNG. MÃ MÔ HÌNH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(model.getModelName()))
            return "KHÔNG THÀNH CÔNG. TÊN MÔ HÌNH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (model.getRoleGroup() == null)
            return "KHÔNG THÀNH CÔNG. NHÓM QUYỀN MÔ HÌNH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (CollectionUtils.isEmpty(model.getQuestions()))
            return "KHÔNG THÀNH CÔNG. DANH SÁCH CÂU HỎI CỦA MÔ HÌNH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        Set<String> questionIds = model.getQuestions().stream()
                .map(Question::getId)
                .filter(StringUtils::hasLength)
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(questionIds))
            return "KHÔNG THÀNH CÔNG. DANH SÁCH CÂU HỎI CỦA MÔ HÌNH KHÔNG ĐƯỢC ĐỂ TRỐNG";
        return null;
    }
}
