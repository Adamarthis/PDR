package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.response.HttpResponseUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;

public class AbsolutePathCheck implements Executable {
    private final String allowed_dir, dir, field;

    public AbsolutePathCheck(String allowed_dir, String dir, String field) {
        this.allowed_dir = allowed_dir;
        this.dir = dir;
        this.field = field;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(field);

        Path path = Paths.get(dir, name).toAbsolutePath().normalize();

        System.out.println(path + " " + allowed_dir);

        if (path.toString().startsWith(allowed_dir)) {
            return null;
        }
        else {
            return HttpResponseUtils.createNotFoundResponse("Path is dangerous");
        }
    }
}
