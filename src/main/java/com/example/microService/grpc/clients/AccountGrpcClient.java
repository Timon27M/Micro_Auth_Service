package com.example.microService.grpc.clients;

import com.finflow.schemas.grpc.account.AccountServiceGrpc;
import com.finflow.schemas.grpc.account.AddToCacheAccountDataRequest;
import com.finflow.schemas.grpc.account.AddToCacheAccountDataResponse;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class AccountGrpcClient {

    @GrpcClient("account-service")
    private AccountServiceGrpc.AccountServiceStub asyncAccountStub;

    public void addToCacheAccountData(UUID userId) {
        AddToCacheAccountDataRequest request =
                AddToCacheAccountDataRequest.newBuilder().setUserId(userId.toString()).build();

        asyncAccountStub.addToCacheAccountData(request, new StreamObserver<AddToCacheAccountDataResponse>() {
            @Override
            public void onNext(AddToCacheAccountDataResponse value) {
            }

            @Override
            public void onError(Throwable t) {
                log.warn("gRPC cache warmup failed for userId={}", userId, t);
            }

            @Override
            public void onCompleted() {
            }
        });
    }
}
