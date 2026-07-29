package server_pdr.database.entity;

public class Image {
    private String imagePath;

    public Image() {

    }

    public Image(String image_path) {
        this.imagePath = image_path;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
