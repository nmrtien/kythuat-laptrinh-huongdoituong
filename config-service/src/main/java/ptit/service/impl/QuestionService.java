package ptit.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import ptit.entity.Question;
import ptit.repository.QuestionRepository;
import ptit.service.IQuestion;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Cài đặt nghiệp vụ câu hỏi chấm điểm. */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService implements IQuestion {

    /** Truy cập collection question. */
    private final QuestionRepository questionRepository;

    /**
     * Tạo câu hỏi: kiểm tra dữ liệu và kiểm tra trùng mã.
     * @param question câu hỏi cần tạo
     * @return thông báo kết quả
     */
    @Override
    public String create(Question question) {
        String result = validateQuestion(question);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        List<Question> questions = questionRepository.findAllByQuestionCode(question.getQuestionCode());
        if (!CollectionUtils.isEmpty(questions))
            return "KHÔNG THÀNH CÔNG. MÃ CÂU HỎI ĐÃ TỒN TẠI";
        question.setId(null);
        return saveQuestion(question);
    }


    /**
     * Cập nhật nội dung câu hỏi. Mã câu hỏi và mã mô hình giữ theo dữ liệu đã lưu.
     * @param question thông tin mới, bắt buộc có id
     * @return thông báo kết quả
     */
    @Override
    public String update(Question question) {
        String result = validateQuestion(question);
        if (StringUtils.hasLength(result)) {
            log.error(result);
            return result;
        }
        if (!StringUtils.hasLength(question.getId()))
            return "KHÔNG THÀNH CÔNG. THÔNG TIN ID KHÔNG HỢP LỆ";
        Question questionSaved = questionRepository.findById(question.getId()).orElse(null);
        if (questionSaved == null) {
            result = "KHÔNG THÀNH CÔNG. MÃ ID KHÔNG TỒN TẠI";
            log.error(result);
            return result;
        }
        question.setQuestionCode(questionSaved.getQuestionCode());
        question.setModelCode(questionSaved.getModelCode());
        return saveQuestion(question);
    }


    /** Lấy câu hỏi theo id; trả đối tượng rỗng nếu không tồn tại. */
    @Override
    public Question detail(String id) {
        return questionRepository.findById(id).orElse(new Question());
    }


    /** Lấy toàn bộ câu hỏi. */
    @Override
    public List<Question> list() {
        return questionRepository.findAllByOrderByQuestionNameDesc();
    }


    /** Lấy câu hỏi chưa thuộc mô hình nào. */
    @Override
    public List<Question> listValid() {
        return questionRepository.findAllByModelCodeIsNullOrderByQuestionNameDesc();
    }


    /** Lấy câu hỏi của một mô hình và câu hỏi chưa thuộc mô hình nào. */
    @Override
    public List<Question> listDetail(String modelCode) {
        return questionRepository.findAllByModelCodeOrModelCodeIsNullOrderByQuestionNameDesc(modelCode);
    }


    /** Lấy câu hỏi của một mô hình. */
    @Override
    public List<Question> list(String modelCode) {
        return questionRepository.findAllByModelCode(modelCode);
    }


    /** Lấy câu hỏi của nhiều mô hình. */
    @Override
    public List<Question> list(Set<String> modelCodes) {
        return questionRepository.findAllByModelCodeIn(modelCodes);
    }


    /**
     * Thay danh sách câu hỏi của một mô hình.
     * @param questionIds danh sách id câu hỏi mới
     * @param modelCode mã mô hình
     */
    @Override
    public void updateQuestion(Set<String> questionIds, String modelCode) {
        List<Question> questions = questionRepository.findAllByModelCode(modelCode);
        if (!CollectionUtils.isEmpty(questions)) {
            Set<String> questionIdsSaved = questions.stream()
                    .map(Question::getId)
                    .filter(StringUtils::hasLength)
                    .collect(Collectors.toSet());
            // Gỡ các câu hỏi cũ khỏi mô hình
            questionRepository.updateModelCodeByQuestionIds(questionIdsSaved, null);
        }
        // Gắn các câu hỏi mới vào mô hình
        questionRepository.updateModelCodeByQuestionIds(questionIds, modelCode);
    }


    /** Lưu câu hỏi và trả về thông báo thành công. */
    private String saveQuestion(Question question) {
        questionRepository.save(question);
        String result = "THÀNH CÔNG";
        log.info(result);
        return result;
    }


    /**
     * Kiểm tra mã và nội dung câu hỏi.
     * @return thông báo lỗi, hoặc null nếu hợp lệ
     */
    private String validateQuestion(Question question) {
        if (question == null)
            return "KHÔNG THÀNH CÔNG. THÔNG TIN CÂU HỎI KHÔNG ĐƯỢC PHÉP NULL";
        if (!StringUtils.hasLength(question.getQuestionCode()))
            return "KHÔNG THÀNH CÔNG. MÃ CÂU HỎI KHÔNG ĐƯỢC ĐỂ TRỐNG";
        if (!StringUtils.hasLength(question.getQuestionName()))
            return "KHÔNG THÀNH CÔNG. TÊN CÂU HỎI KHÔNG ĐƯỢC ĐỂ TRỐNG";
        return null;
    }
}
