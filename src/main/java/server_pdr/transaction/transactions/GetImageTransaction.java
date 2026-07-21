package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.Main;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AbsolutePathCheck;
import server_pdr.transaction.check.JWTAccessCheck;
import server_pdr.utils.http.HttpUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;

import java.io.IOException;
import java.util.HashMap;

public class GetImageTransaction extends AbstractTransaction {
    public GetImageTransaction() {
        super.addCheck(new AbsolutePathCheck("image_name"));
        super.addCheck(new JWTAccessCheck(Main.key));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String image_name = params.get("image_name");

        try {
            if (image_name.endsWith(".png")) {
                return HttpResponseUtils.createFileResponse(image_name, ContentType.PNG);
            }
            else if (image_name.endsWith(".jpg") || image_name.endsWith(".jpeg")) {
                return HttpResponseUtils.createFileResponse(image_name, ContentType.JPEG);
            }
        } catch (IOException _) {}

        return ErrorResponseUtils.createNotFoundResponse("File not found");
    }
}