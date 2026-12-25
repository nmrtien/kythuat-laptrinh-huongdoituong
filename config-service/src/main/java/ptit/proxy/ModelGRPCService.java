package ptit.proxy;

import com.hollow.grpc.ModelRequest;
import com.hollow.grpc.ModelResponse;
import com.hollow.grpc.ModelServiceGrpc;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ptit.entity.Model;
import ptit.service.IModel;

import java.util.List;

/**
 * gRPC server của config-service (cổng 9092).
 * Cài đặt ModelService khai báo trong model.proto, được scoring-service gọi.
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class ModelGRPCService extends ModelServiceGrpc.ModelServiceImplBase {

    /** Nghiệp vụ mô hình chấm điểm. */
    private final IModel modelService;
    /** Chuyển đổi Model sang dữ liệu Protobuf. */
    private final GrpcModelMapper grpcModelMapper;

    /**
     * Trả về các mô hình và câu hỏi của một nhóm quyền.
     * @param request chứa roleGroup
     * @param responseObserver đối tượng nhận phản hồi gRPC
     */
    @Override
    public void getModels(ModelRequest request, StreamObserver<ModelResponse> responseObserver) {
        String roleGroup = request.getRoleGroup();
        log.info("getModels with roleGroup: {}", roleGroup);
        List<Model> models = modelService.list(roleGroup);
        ModelResponse response = ModelResponse.newBuilder()
                .addAllModels(grpcModelMapper.toGrpcModelList(models))
                .build();
        // Gửi phản hồi và kết thúc lời gọi
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
