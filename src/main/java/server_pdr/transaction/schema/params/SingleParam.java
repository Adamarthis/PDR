package server_pdr.transaction.schema.params;

public class SingleParam extends RedirectParam {
    private String name;

    public SingleParam(String name) {
        super(name, name);

        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
