package server_pdr.database.entity;

public class Theme {
    private int id;
    private String description;

    public Theme() {

    }

    public Theme(String description) {
        this.description = description;
    }

    public Theme(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", description: " + description +
                "]";
    }
}
