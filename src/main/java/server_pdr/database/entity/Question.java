package server_pdr.database.entity;

public class Question {
    private int id, tid;
    private String description, image_path;

    public Question() {

    }

    public Question(int tid, String description, String image_path) {
        this.tid = tid;
        this.description = description;
        this.image_path = image_path;
    }

    public Question(int id, int tid, String description, String image_path) {
        this.id = id;
        this.tid = tid;
        this.description = description;
        this.image_path = image_path;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTid() {
        return tid;
    }

    public void setTid(int tid) {
        this.tid = tid;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage_path() {
        return image_path;
    }

    public void setImage_path(String image_path) {
        this.image_path = image_path;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", tid: " + tid +
                ", description: " + description +
                ", image_path: " + image_path +
                "]";
    }
}
