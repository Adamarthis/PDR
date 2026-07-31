package server_pdr.transaction;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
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

    public void register(String method, String url, ITransaction transaction, HashMap<String, String> redirect) {
        if (!transactionSchemas.containsKey(method.toLowerCase())) {
            transactionSchemas.put(method.toLowerCase(), new ArrayList<>());
        }

        transactionSchemas.get(method.toLowerCase()).add(new TransactionSchema(TransactionSchemaUtils.parse(url, "/"), transaction, redirect));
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

    public IHttpResponse execute(String method, String url, IHttpRequest request, IHttpResponseFactory responseFactory) throws Exception {
        String[] values = TransactionSchemaUtils.separate(url, "/");

        TransactionSchema schema = get(method, url);

        if (schema == null) {
            return null;
        }

        ITransaction transaction = schema.getTransaction();

        HashMap<String, String> params = TransactionSchemaUtils.extractParams(values, schema.getSchema());
        TransactionSchemaUtils.supportParams(values[values.length - 1], params, schema.getRedirect()); //add params

        IHttpResponse response = transaction.check(request, params, responseFactory);

        if (response == null) {
            return transaction.execute(request, params, responseFactory);
        }

        return response;
    }
}