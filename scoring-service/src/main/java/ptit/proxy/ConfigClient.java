package ptit.proxy;

import com.hollow.grpc.ModelData;
import com.hollow.grpc.ModelRequest;
import com.hollow.grpc.ModelResponse;
import com.hollow.grpc.ModelServiceGrpc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import ptit.entity.Model;

import java.util.List;

/** API GỌI RA NGOÀI SERVICE (gRPC): config-service, cổng 9092. */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigClient {

    /** Stub gRPC đồng bộ, địa chỉ khai báo tại grpc.client.model-service.address. */
    @GrpcClient("model-service")
    private ModelServiceGrpc.ModelServiceBlockingStub modelServiceStub;

    /** Chuyển dữ liệu Protobuf thành Model, Question. */
    private final ClientModelMapper clientModelMapper;


    /**
     * Gọi hàm GetModels khai báo trong model.proto.
     * @param roleGroup nhóm quyền cần lấy mô hình
     * @return danh sách mô hình kèm câu hỏi
     */
    public List<Model> getModels(String roleGroup) {
        // 1. Tạo request
        ModelRequest request = ModelRequest.newBuilder()
                .setRoleGroup(roleGroup)
                .build();

        // 2. Gọi gRPC Server nhận ModelResponse
        ModelResponse response = modelServiceStub.getModels(request);

        // 3. Lấy List<ModelData> từ Protobuf Response bằng getModelsList()
        List<ModelData> protoModelList = response.getModelsList();

        // 4. Map toàn bộ danh sách Proto sang List<ModelDto> của Client
        return clientModelMapper.toDtoList(protoModelList);
    }
}
