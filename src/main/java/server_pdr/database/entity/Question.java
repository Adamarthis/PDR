package server_pdr.database.entity;

public class Question {
    private int id, tid;
    private String description, imagePath;

    public Question() {

    }

    public Question(int tid, String description, String image_path) {
        this.tid = tid;
        this.description = description;
        this.imagePath = image_path;
    }

    public Question(int id, int tid, String description, String image_path) {
        this.id = id;
        this.tid = tid;
        this.description = description;
        this.imagePath = image_path;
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

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", tid: " + tid +
                ", description: " + description +
                ", image_path: " + imagePath +
                "]";
    }
}
