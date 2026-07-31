package server_pdr.transaction.schema.params;

public class RedirectParam {
    private final String outsideName, insideName;

    public RedirectParam(String outsideName, String insideName) {
        this.outsideName = outsideName;
        this.insideName = insideName;
    }

    public String getOutsideName() {
        return outsideName;
    }

    public String getInsideName() {
        return insideName;
    }
}
