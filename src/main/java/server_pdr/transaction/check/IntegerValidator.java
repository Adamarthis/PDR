package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.NettyErrorResponseUtils;

import java.util.HashMap;

public class IntegerValidator implements Executable {
    private final String field;

    public IntegerValidator(String field) {
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String value = params.get(field);

        try {
            Integer.parseInt(value);

            return null;
        }
        catch (NumberFormatException e) {
            return NettyErrorResponseUtils.createNotFoundResponse("Question's id is not an integer");
        }
    }
}