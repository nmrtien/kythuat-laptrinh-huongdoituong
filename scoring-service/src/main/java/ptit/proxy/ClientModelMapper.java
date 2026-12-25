package ptit.proxy;

import com.hollow.grpc.ModelData;
import com.hollow.grpc.QuestionData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import ptit.entity.Model;
import ptit.entity.Question;

import java.util.List;

/**
 * Chuyển dữ liệu Protobuf nhận từ config-service thành đối tượng nội bộ.
 * MapStruct tự sinh phần cài đặt khi biên dịch.
 */
@Mapper(
        componentModel = "spring",
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface ClientModelMapper {

    /** Chuyển danh sách mô hình. */
    List<Model> toDtoList(List<ModelData> grpcModels);

    /** Chuyển một câu hỏi; các trường trùng tên được khớp tự động. */
    Question toQuestionDto(QuestionData grpcQuestion);

    /**
     * Chuyển một mô hình.
     * Trường questions trong file proto sinh ra getQuestionsList() nên cần khai báo ánh xạ.
     */
    @Mapping(source = "questionsList", target = "questions")
    Model toModelDto(ModelData grpcModel);

}
