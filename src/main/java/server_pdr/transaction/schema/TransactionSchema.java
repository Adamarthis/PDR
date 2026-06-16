package server_pdr.transaction.schema;

import com.mysql.cj.conf.ConnectionUrlParser.Pair;
import server_pdr.transaction.ITransaction;

import java.util.List;

public class TransactionSchema {
    private List<Pair<String, StringType>> schema;
    private ITransaction transaction;

    public TransactionSchema() {

    }

    public TransactionSchema(List<Pair<String, StringType>> schema, ITransaction transaction) {
        this.schema = schema;
        this.transaction = transaction;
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
}
