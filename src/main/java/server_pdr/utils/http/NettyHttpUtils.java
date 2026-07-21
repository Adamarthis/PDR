package server_pdr.utils.http;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpMessage;
import io.netty.util.CharsetUtil;

@Deprecated
public class NettyHttpUtils {

    public static String getHeader(HttpMessage message, String header) {
        return message.headers().get(header);
    }

    public static String getHeader(HttpMessage message, CharSequence header) {
        return message.headers().get(header);
    }

    public static String getJson(FullHttpRequest request) {
        String header = NettyHttpUtils.getHeader(request, "content-type");

        if (header == null || !header.toLowerCase().contains(ContentType.JSON)) {
            return null;
        }

        ByteBuf content = request.content();
        return content.toString(CharsetUtil.UTF_8);
    }
}