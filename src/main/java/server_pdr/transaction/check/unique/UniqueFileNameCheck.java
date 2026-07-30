package server_pdr.transaction.check.unique;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class UniqueFileNameCheck implements Executable {
    private final String field;

    public UniqueFileNameCheck(String field) {
        this.field = field;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String name = params.get(field);

        if (!FileUtils.fileNameIsValid(name)) {
            return ErrorResponseUtils.createBadRequestResponse("File's name is invalid. File name pattern: " + FileUtils.SAFE_FILENAME_PATTERN_STRING, responseFactory);
        }

        if (FileUtils.fileNameExists(name)) {
            return ErrorResponseUtils.createBadRequestResponse("File name is already exists", responseFactory);
        }

        return null;
    }
}