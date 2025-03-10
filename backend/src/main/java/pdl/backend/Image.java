package pdl.backend;

import org.springframework.http.MediaType;

public class Image {
  /*
   * Classe orientée objet qui représente une image
   * et ses métadonnées.
   *
   */

  public long id;
  public String name;
  public String format;
  public String size;
  public byte[] image;
  public float[] histogram_2D;
  public float[] histogram_3D;
  public MediaType mediaType;
  // private static Long count = Long.valueOf(0);

  public Image(int id, String name, String format, String size, byte[] img) {
    this.id = id;
    this.name = name;
    this.format = format;
    this.size = size;
    this.image = img;

    if (format.equals("jpg") || format.equals("jpeg")) {
      mediaType = MediaType.IMAGE_JPEG;
    } else {
      mediaType = MediaType.IMAGE_PNG;
    }
  }

  public long getId() {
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

  public MediaType getType() {
    return mediaType;
  }

  public float[] getHistogram2D() {
    return histogram_2D;
  }

  public float[] getHistogram3D() {
    return histogram_3D;
  }
}