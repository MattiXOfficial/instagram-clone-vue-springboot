package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ImageRepository implements InitializingBean {

  @Autowired private JdbcTemplate jdbcTemplate;

  public static String names[];

  @Override
  public void afterPropertiesSet() throws Exception {
    // Drop table
    jdbcTemplate.execute("DROP TABLE IF EXISTS images");

    // Create table
    this.jdbcTemplate.execute(
        "CREATE TABLE IF NOT EXISTS images (id bigserial PRIMARY KEY, name character varying(255), img bytea NOT NULL, size character varying(255), format character varying(255))");

    // récupérer le dossier images
    File folder_images = new File("./images");
    if (folder_images.isDirectory()) {
      for (final File fileEntry : folder_images.listFiles()) {
        // ajout des fichiers dans la bdd
        if (fileEntry.getName().contains("jpg") ||
            fileEntry.getName().contains("png")) {

          addImage(fileEntry);

        } else {
          System.err.println(fileEntry.getName() +
                             ": Fichier n'est pas au bon format.");
        }
      }
    } else {
      System.err.println("Le dossier images n'existe pas.");
    }
  }

  public byte[] readFileToByteArray(File file) throws IOException {
    byte[] bytesArray = new byte[(int)file.length()];
    try (InputStream inputStream = new FileInputStream(file)) {
      inputStream.read(bytesArray);
    }
    return bytesArray;
  }

  public int getNbImages() {
    return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM images",
                                       Integer.class);
  }

  public String getImagesName(String name) {
    return jdbcTemplate.queryForObject("SELECT id FROM images WHERE name = ?",
                                       String.class, name);
  }

  public byte[] getImageByID(int id) {
    return jdbcTemplate.queryForObject("SELECT img FROM images WHERE id = ?",
                                       byte[].class, id);
  }

  public void deleteImageByID(int id) {
    jdbcTemplate.update("DELETE img FROM images WHERE id = ?", id);
  }

  public void addImage(File img) throws IOException {
    byte[] imageBytes = readFileToByteArray(img);
    String insertQuery =
        "INSERT INTO images (name, img, size, format) VALUES (?, ?, ?, ?)";
    // image size data
    BufferedImage bimg = ImageIO.read(img);
    int width = bimg.getWidth();
    int height = bimg.getHeight();
    jdbcTemplate.update(insertQuery, img.getName(), imageBytes,
                        width + "x" + height,
                        img.getName().substring(img.getName().length() - 3,
                                                img.getName().length()));
  }

  public List<Image> getAvailableImages() {
    String query = "SELECT id, name, format, size, img FROM images";
    return jdbcTemplate.query(
        query,
        (rs, rowNum)
            -> new Image(rs.getInt("id"), rs.getString("name"),
                         rs.getString("format"), rs.getString("size"),
                         rs.getBytes("img")));
  }
}