package pdl.backend;

public class ImageSQL {

    /*
     * Classe orientée objet qui représente une image
     * et ses métadonnées.
     * 
     */

    public int id;
    public String name;
    public String format;
    public String size;
    public byte[] image;

    public ImageSQL(int id, String name, String format, String size, byte[] img) {
        this.id = id;
        this.name = name;
        this.format = format;
        this.size = size;
        this.image = img;
    }

    public int getId() {
        return id;
    }
   
    public String getName() {
        return name;
    }

    public String getFormat() {
        return format;
    }

    public String getSize() {
        return size;
    }

    public byte[] getImage() {
        return image;
    }
}