package pdl.backend;

import org.springframework.http.MediaType;

public class Image {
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
  public MediaType mediaType;
  public int count;

  public Image(int id, String name, String format, String size, byte[] img) {
    this.id = id;
    this.name = name;
    this.format = format;
    this.size = size;
    this.image = img;

    if (format.equals("jpg") || format.equals("jpeg")) {
      mediaType = MediaType.IMAGE_JPEG;
    } else {
      mediaType = mediaType.IMAGE_PNG;
    }
  }

  public int getId() { return id; }

  public String getName() { return name; }

  public String getFormat() { return format; }

  public String getSize() { return size; }

  public byte[] getImage() { return image; }

  public MediaType getType() { return mediaType; }
}
