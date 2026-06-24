package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.response.HttpResponseUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;

public class AbsolutePathCheck implements Executable {
    private final String dir, field;
    private final Path allowedDir;

    public AbsolutePathCheck(String allowed_dir, String dir, String field) {
        this.allowedDir = Paths.get(allowed_dir).toAbsolutePath().normalize();
        this.dir = dir;
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(field);

        if (name == null || name.contains("..") || name.contains("/") || name.contains("\\")) {
            return HttpResponseUtils.createNotFoundResponse("Invalid file requested");
        }

        Path targetPath = Paths.get(dir, name).toAbsolutePath().normalize();

        if (targetPath.startsWith(allowedDir)) {
            return null;
        }

        return HttpResponseUtils.createNotFoundResponse("Access denied");
    }
}