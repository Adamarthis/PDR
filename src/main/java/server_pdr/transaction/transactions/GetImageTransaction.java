package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.Main;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AbsolutePathCheck;
import server_pdr.transaction.check.JWTAccessCheck;
import server_pdr.utils.http.*;

import java.util.HashMap;

public class GetImageTransaction extends AbstractTransaction {
    public GetImageTransaction() {
        super.addCheck(new AbsolutePathCheck("image_name"));
        super.addCheck(new JWTAccessCheck(Main.key));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String image_name = params.get("image_name");

        if (image_name.endsWith(".png")) {
            return HttpResponseUtils.createFileResponse(image_name, ContentType.PNG, responseFactory);
        }
        else if (image_name.endsWith(".jpg") || image_name.endsWith(".jpeg")) {
            return HttpResponseUtils.createFileResponse(image_name, ContentType.JPEG, responseFactory);
        }

        return ErrorResponseUtils.createNotFoundResponse("File not found", responseFactory);
    }
}