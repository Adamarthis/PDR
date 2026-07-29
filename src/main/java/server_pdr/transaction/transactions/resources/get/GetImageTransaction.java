package server_pdr.transaction.transactions.resources.get;

import server_pdr.Main;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.FileNameCheck;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.auth.JwtAccessCheck;
import server_pdr.utils.http.*;

import java.util.HashMap;

public class GetImageTransaction extends AbstractTransaction {
    public GetImageTransaction() {
        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.CLIENT));
        super.addCheck(new FileNameCheck("image_name"));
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

        return ErrorResponseUtils.createNotFoundResponse("Unknown file error, filename: " + image_name, responseFactory);
    }
}