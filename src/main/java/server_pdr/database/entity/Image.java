package server_pdr.database.entity;

public class Image {
    private String image_path;

    public Image() {

    }

    public Image(String image_path) {
        this.image_path = image_path;
    }

    public String getImage_path() {
        return image_path;
    }

    public void setImage_path(String image_path) {
        this.image_path = image_path;
    }
}
