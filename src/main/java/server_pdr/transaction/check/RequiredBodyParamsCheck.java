package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.NettyErrorResponseUtils;
import server_pdr.utils.http.NettyHttpUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class RequiredBodyParamsCheck implements Executable {
    private final String[] requiredParams;

    public RequiredBodyParamsCheck(String[] requiredParams) {
        this.requiredParams = requiredParams;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String body = NettyHttpUtils.getJson(request);

        if (body == null) {
            return NettyErrorResponseUtils.createBadRequestResponse("Body must be in json format"); //тело не json или заголовка нет вообще
        }

        HashMap<String, String> map = JsonUtils.toFlatMap(body);

        if (map == null) {
            return NettyErrorResponseUtils.createBadRequestResponse("Json body is invalid"); //тело не соответствует json-у, jackson не смог спарсить карту
        }

        for (String key : this.requiredParams) {
            if (!map.containsKey(key)) {
                return NettyErrorResponseUtils.createBadRequestResponse("Missing body param '" + key + "'"); //какого-то ключа нет
            }
        }

        for (String key : this.requiredParams) {
            params.put(key, map.get(key)); //добавление в параметры поля из тела за ключом
        }

        return null; //успешно
    }
}