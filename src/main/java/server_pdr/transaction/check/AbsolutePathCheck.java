package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.response.HttpResponseUtils;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.regex.Pattern;

public class AbsolutePathCheck implements Executable {
    private final String field;

    public AbsolutePathCheck(String field) {
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(field);

        if (name == null || !FileUtils.isValidFileName(name)) {
            return HttpResponseUtils.createNotFoundResponse("File not found");
        }

        if (!FileUtils.existsInAllowedDir(name)) {
            return HttpResponseUtils.createNotFoundResponse("File not found");
        }

        return null;
    }
}