package com.copyctrl.message.config;

import com.copyctrl.campus.common.constant.HttpConstant;

import javax.websocket.HandshakeResponse;
import javax.websocket.server.HandshakeRequest;
import javax.websocket.server.ServerEndpointConfig;
import java.util.List;
import java.util.Map;

/**
 * 把握手请求里的 token 放进会话，供 onOpen 和登录用户对照。
 */
public class WebSocketTokenConfigurator extends ServerEndpointConfig.Configurator {

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        String token = header(request, HttpConstant.AUTHORIZATION);
        if (token != null && !token.isEmpty()) {
            sec.getUserProperties().put(HttpConstant.AUTHORIZATION, token);
        }
    }

    private static String header(HandshakeRequest request, String name) {
        Map<String, List<String>> headers = request.getHeaders();
        if (headers == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey() != null
                    && entry.getKey().equalsIgnoreCase(name)
                    && entry.getValue() != null
                    && !entry.getValue().isEmpty()) {
                return entry.getValue().get(0);
            }
        }
        return null;
    }
}
