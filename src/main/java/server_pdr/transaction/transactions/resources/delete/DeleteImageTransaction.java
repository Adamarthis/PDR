package server_pdr.transaction.transactions.resources.delete;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.ThemeDao;
import server_pdr.database.entity.Image;
import server_pdr.database.entity.Theme;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.FileNameCheck;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.JwtAccessCheck;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;

public class DeleteImageTransaction extends AbstractTransaction {
    public DeleteImageTransaction() {
        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.ADMIN));
        super.addCheck(new FileNameCheck("image_path")); //Существует ли такой файл
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String image_path = params.get("image_path");

        try {
            FileUtils.deleteFile(image_path);
        }
        catch (IOException e) {
            return ErrorResponseUtils.createInternalServerError("Unknown file delete error. File was not deleted", responseFactory);
        }

        Image image = new Image(image_path);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(image), ContentType.JSON, responseFactory);
    }
}
