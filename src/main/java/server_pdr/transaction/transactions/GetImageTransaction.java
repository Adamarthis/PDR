package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AbsolutePathCheck;
import server_pdr.utils.http.response.HttpResponseUtils;

import java.io.IOException;
import java.util.HashMap;

public class GetImageTransaction extends AbstractTransaction {
    private final String dir;

    public GetImageTransaction(String allowed_dir, String dir) {
        this.dir = dir;

        super.checks.add(new AbsolutePathCheck(allowed_dir, dir, "image_name"));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String image_name = params.get("image_name");

        try {
            if (image_name.endsWith(".png")) {
                return HttpResponseUtils.createFileResponse(dir, image_name, HttpResponseUtils.PNG);
            }
            else if (image_name.endsWith(".jpg") || image_name.endsWith(".jpeg")) {
                return HttpResponseUtils.createFileResponse(dir, image_name, HttpResponseUtils.JPEG);
            }
        } catch (IOException _) {}

        return HttpResponseUtils.createNotFoundResponse("File not found");
    }
}