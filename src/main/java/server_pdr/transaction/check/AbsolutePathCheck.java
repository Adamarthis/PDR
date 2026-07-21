package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.file.FileUtils;
import server_pdr.utils.http.NettyErrorResponseUtils;

import java.util.HashMap;

public class AbsolutePathCheck implements Executable {
    private final String field;

    public AbsolutePathCheck(String field) {
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(field);

        if (!FileUtils.isValidFileName(name)) {
            return NettyErrorResponseUtils.createNotFoundResponse("File not found");
        }

        if (!FileUtils.existsInAllowedDir(name)) {
            return NettyErrorResponseUtils.createNotFoundResponse("File not found");
        }

        return null;
    }
}