package server_pdr.transaction.check;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

@Deprecated
public class AbsolutePathCheck implements Executable {
    private final String field;

    public AbsolutePathCheck(String field) {
        this.field = field;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String name = params.get(field);

        if (!FileUtils.isValidFileName(name)) {
            return ErrorResponseUtils.createNotFoundResponse("File not found", responseFactory);
        }

        if (!FileUtils.existsInAllowedDir(name)) {
            return ErrorResponseUtils.createNotFoundResponse("File not found", responseFactory);
        }

        return null;
    }
}