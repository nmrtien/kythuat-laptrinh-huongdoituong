package ptit.proxy;

import com.hollow.grpc.ModelData;
import com.hollow.grpc.QuestionData;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import ptit.entity.Model;
import ptit.entity.Question;

import java.util.List;

/**
 * Chuyển đổi dữ liệu nội bộ sang dữ liệu Protobuf.
 * MapStruct tự sinh phần cài đặt khi biên dịch.
 */
@Mapper(
        componentModel = "spring",
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface GrpcModelMapper {

    /** Chuyển danh sách mô hình. */
    List<ModelData> toGrpcModelList(List<Model> models);

    /** Chuyển một mô hình kèm danh sách câu hỏi. */
    @Mapping(source = "questions", target = "questionsList")
    ModelData toGrpcModel(Model model);

    /** Chuyển một câu hỏi. */
    QuestionData toGrpcQuestion(Question question);
}
