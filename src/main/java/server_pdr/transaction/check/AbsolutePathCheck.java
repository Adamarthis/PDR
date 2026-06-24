package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.response.HttpResponseUtils;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.regex.Pattern;

public class AbsolutePathCheck implements Executable {
    private static final Pattern SAFE_FILENAME =
            Pattern.compile("^[a-zA-Z0-9_\\-]{1,128}\\.(png|jpg|jpeg)$");

    private final Path allowedDir;
    private final String dir;
    private final String field;

    public AbsolutePathCheck(String allowed_dir, String dir, String field) {
        this.allowedDir = Paths.get(allowed_dir).toAbsolutePath().normalize();
        this.dir = dir;
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(field);

        if (name == null || !SAFE_FILENAME.matcher(name).matches()) {
            return HttpResponseUtils.createNotFoundResponse("File not found");
        }

        Path targetPath = Paths.get(dir, name).toAbsolutePath().normalize();

        if (!targetPath.startsWith(allowedDir)) {
            return HttpResponseUtils.createNotFoundResponse("File not found");
        }

        return null;
    }
}