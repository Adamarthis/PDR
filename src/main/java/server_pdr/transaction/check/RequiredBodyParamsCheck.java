package server_pdr.transaction.check;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class RequiredBodyParamsCheck implements Executable {
    private final String[] requiredParams;

    public RequiredBodyParamsCheck(String[] requiredParams) {
        this.requiredParams = requiredParams;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String body = HttpUtils.getJson(request);

        if (body == null) {
            return ErrorResponseUtils.createBadRequestResponse("Body must be in json format", responseFactory); //тело не json или заголовка нет вообще
        }

        HashMap<String, String> map = JsonUtils.toFlatMap(body);

        if (map == null) {
            return ErrorResponseUtils.createBadRequestResponse("Json body is invalid", responseFactory); //тело не соответствует json-у, jackson не смог спарсить карту
        }

        for (String key : this.requiredParams) {
            if (!map.containsKey(key)) {
                return ErrorResponseUtils.createBadRequestResponse("Missing body param '" + key + "'", responseFactory); //какого-то ключа нет
            }
        }

        for (String key : this.requiredParams) {
            params.put(key, map.get(key)); //добавление в параметры поля из тела за ключом
        }

        return null; //успешно
    }
}