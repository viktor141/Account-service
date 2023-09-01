package com.rugid.account.core.adapter;

import com.rugid.account.GrpcServiceGrpc;
import com.rugid.account.ImageDeleteRequest;
import com.rugid.account.port.output.GRPCOutputManager;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import java.net.URL;
@Slf4j
public class GRPCAdapter implements GRPCOutputManager {

    @Value("${grpc.server}")
    String mediaServer;

    @Override
    public void sendDeletePictureMessage(URL url) {
        ManagedChannel channel = ManagedChannelBuilder
                .forTarget(mediaServer)
                .usePlaintext()
                .build();


        GrpcServiceGrpc.GrpcServiceFutureStub grpcOutputManagerStub
                = GrpcServiceGrpc.newFutureStub(channel);

        ImageDeleteRequest request = ImageDeleteRequest
                .newBuilder()
                .setUrl(url.toString())
                .build();

        grpcOutputManagerStub.delete(request);
        log.debug("Url: "+url+" is send to delete");
        channel.shutdownNow();
    }
}
