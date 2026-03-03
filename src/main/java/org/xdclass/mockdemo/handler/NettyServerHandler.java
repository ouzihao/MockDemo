package org.xdclass.mockdemo.handler;


import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.xdclass.mockdemo.controller.UserProfileController;

import java.nio.charset.StandardCharsets;

@Component
@ChannelHandler.Sharable
public class NettyServerHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Autowired
    private UserProfileController userProfileController;


    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, FullHttpRequest fullHttpRequest) throws Exception {
        String uri = fullHttpRequest.uri();
        String responseContent;

        if (uri.startsWith("/analyze/")) {
            int start = 9;
            int mid = uri.indexOf('/', start);
            if (mid > start && mid + 1 < uri.length()) {
                String userId = uri.substring(start, mid);
                String tag = uri.substring(mid + 1);
                responseContent = userProfileController.handleAnalyze(userId, tag);
            } else {
                responseContent = "Invalid Params";
            }
        } else if (uri.startsWith("/getProfile/")) {
            int start = 12;
            if (start < uri.length()) {
                String userId = uri.substring(start);
                responseContent = userProfileController.handleGetProfile(userId);
            } else {
                responseContent = "Invalid Params";
            }
        } else {
            responseContent = "404 Not Found";
        }

        byte[] content = responseContent.getBytes(StandardCharsets.UTF_8);
        sendResponse(channelHandlerContext, content, fullHttpRequest);

    }

    private void sendResponse(ChannelHandlerContext context, byte[] responseContent, FullHttpRequest fullHttpRequest) {
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.wrappedBuffer(responseContent));
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        // 压测建议开启 Keep-Alive
        boolean keepAlive = HttpUtil.isKeepAlive(fullHttpRequest);
        if (keepAlive) {
            response.headers().set(HttpHeaderNames.CONNECTION, HttpHeaderValues.KEEP_ALIVE);
            context.writeAndFlush(response);
        } else {
            context.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        }



    }


}
