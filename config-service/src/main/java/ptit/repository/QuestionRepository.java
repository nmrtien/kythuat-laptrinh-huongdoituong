package ptit.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import ptit.entity.Question;

import java.util.List;
import java.util.Set;

/** Truy vấn collection question bằng Spring Data MongoDB. */
public interface QuestionRepository extends MongoRepository<Question, String> {

    /** Tìm câu hỏi của nhiều mô hình. */
    List<Question> findAllByModelCodeIn(Set<String> modelCodes);

    /** Tìm câu hỏi của một mô hình. */
    List<Question> findAllByModelCode(String modelCode);

    /** Tìm theo mã câu hỏi, dùng để kiểm tra trùng. */
    List<Question> findAllByQuestionCode(String questionCode);

    /** Lấy tất cả, sắp xếp giảm dần theo nội dung. */
    List<Question> findAllByOrderByQuestionNameDesc();

    /** Lấy các câu hỏi chưa thuộc mô hình nào. */
    List<Question> findAllByModelCodeIsNullOrderByQuestionNameDesc();

    /** Lấy câu hỏi của một mô hình và câu hỏi chưa thuộc mô hình nào. */
    List<Question> findAllByModelCodeOrModelCodeIsNullOrderByQuestionNameDesc(String modelCode);

    /**
     * Gán mã mô hình cho nhiều câu hỏi trong một lệnh cập nhật.
     * @param questionIds danh sách id câu hỏi
     * @param modelCode mã mô hình, truyền null để gỡ câu hỏi khỏi mô hình
     */
    @Query("{ '_id': { $in: ?0 } }")
    @Update("{ '$set': { 'modelCode': ?1 } }")
    void updateModelCodeByQuestionIds(Set<String> questionIds, String modelCode);

}