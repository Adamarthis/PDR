package server_pdr.transaction.schema;

import server_pdr.transaction.ITransaction;
import server_pdr.utils.pair.Pair;

import java.util.HashMap;
import java.util.List;

public class TransactionSchema {
    private List<Pair<String, StringType>> schema;
    private ITransaction transaction;
    private HashMap<String, String> redirect;

    public TransactionSchema() {

    }

    public TransactionSchema(List<Pair<String, StringType>> schema, ITransaction transaction, HashMap<String, String> redirect) {
        this.schema = schema;
        this.transaction = transaction;
        this.redirect = redirect;
    }

    public TransactionSchema(List<Pair<String, StringType>> schema, ITransaction transaction) {
        this(schema, transaction, new HashMap<>());
    }

    public List<Pair<String, StringType>> getSchema() {
        return schema;
    }

    public void setSchema(List<Pair<String, StringType>> schema) {
        this.schema = schema;
    }

    public ITransaction getTransaction() {
        return transaction;
    }

    public void setTransaction(ITransaction transaction) {
        this.transaction = transaction;
    }

    public HashMap<String, String> getRedirect() {
        return redirect;
    }

    public void setRedirect(HashMap<String, String> redirect) {
        this.redirect = redirect;
    }
}
