package server_pdr.transaction.transactions.resources.post;

import server_pdr.Main;
import server_pdr.database.entity.Image;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.*;
import server_pdr.transaction.check.auth.JwtAccessCheck;
import server_pdr.transaction.check.unique.UniqueFileNameCheck;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.io.IOException;
import java.util.HashMap;

public class PostImageTransaction extends AbstractTransaction {
    public PostImageTransaction() {
        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.ADMIN));
        super.addCheck(new RequiredHeaderParamCheck("X-File-Path", "image_name")); //взять из заголовка X-File-Path и записать в params
        super.addCheck(new UniqueFileNameCheck("image_name")); //проверка на валидность пути для создания по нему файла
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String image_name = params.get("image_name");

        try {
            FileUtils.saveBytes(image_name, request.getBody()); //сохраняю файл по указанному пути
        }
        catch (IOException e) {
            return ErrorResponseUtils.createInternalServerError("Unknown file save error. File wasn't saved", responseFactory);
        }

        Image image = new Image(image_name);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(image), ContentType.JSON, responseFactory);
    }
}
