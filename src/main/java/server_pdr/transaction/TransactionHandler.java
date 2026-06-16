package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.schema.TransactionSchema;
import server_pdr.utils.transaction.schema.TransactionSchemaUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TransactionHandler {
    private final HashMap<String, List<TransactionSchema>> transactionSchemas;

    public TransactionHandler() {
        this.transactionSchemas = new HashMap<>();
    }

    public void register(String method, String url, ITransaction transaction) {
        if (!transactionSchemas.containsKey(method.toLowerCase())) {
            transactionSchemas.put(method.toLowerCase(), new ArrayList<>());
        }

        transactionSchemas.get(method.toLowerCase()).add(new TransactionSchema(TransactionSchemaUtils.parse(url, "/"), transaction));
    }

    public TransactionSchema get(String method, String url) {
        String[] values = TransactionSchemaUtils.separate(url, "/");

        List<TransactionSchema> schemas = transactionSchemas.get(method.toLowerCase());

        if (schemas == null) {
            return null;
        }

        for (TransactionSchema schema : schemas) {
            if (TransactionSchemaUtils.similar(values, schema.getSchema())) {
                return schema;
            }
        }

        return null;
    }

    public FullHttpResponse execute(String method, String url, FullHttpRequest request) {
        String[] values = TransactionSchemaUtils.separate(url, "/");

        TransactionSchema schema = get(method, url);

        if (schema == null) {
            return null;
        }

        ITransaction transaction = schema.getTransaction();

        HashMap<String, String> params = TransactionSchemaUtils.extractParams(values, schema.getSchema());

        FullHttpResponse response = transaction.check(request, params);

        if (response == null) {
            return transaction.execute(request, params);
        }

        return response;
    }
}