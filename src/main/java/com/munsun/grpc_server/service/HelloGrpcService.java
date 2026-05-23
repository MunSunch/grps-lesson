package com.munsun.grpc_server.service;

import com.munsun.grpc_server.proto.HelloReply;
import com.munsun.grpc_server.proto.HelloRequest;
import com.munsun.grpc_server.proto.HelloServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class HelloGrpcService extends HelloServiceGrpc.HelloServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(HelloGrpcService.class);

    @Override
    public void sayHello(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
        log.info("sayHello called with name='{}'", request.getName());

        if (request.getName().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("name must not be blank")
                    .asRuntimeException());
            return;
        }

        HelloReply reply = HelloReply.newBuilder()
                .setMessage("Hello, " + request.getName() + "!")
                .setServerTimestampMs(System.currentTimeMillis())
                .build();

        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }

    @Override
    public void lotsOfReplies(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
        int count = Math.max(1, request.getRepeatCount());
        log.info("lotsOfReplies called: name='{}', count={}", request.getName(), count);

        for (int i = 1; i <= count; i++) {
            HelloReply reply = HelloReply.newBuilder()
                    .setMessage("Hello #" + i + ", " + request.getName())
                    .setServerTimestampMs(System.currentTimeMillis())
                    .build();
            responseObserver.onNext(reply);
        }
        responseObserver.onCompleted();
    }
}
