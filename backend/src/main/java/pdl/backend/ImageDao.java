package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ImageDao implements Dao<Image>, InitializingBean {

  private final Map<Integer, Image> images = new HashMap<>();
  @Autowired private JdbcTemplate jdbcTemplate;

  public ImageDao() {}

  public byte[] readFileToByteArray(File file) throws IOException {
    byte[] bytesArray = new byte[(int)file.length()];
    try (InputStream inputStream = new FileInputStream(file)) {
      inputStream.read(bytesArray);
    }
    return bytesArray;
  }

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

          String name = fileEntry.getName();
          BufferedImage bimg = ImageIO.read(fileEntry.getAbsoluteFile());
          int width = bimg.getWidth();
          int height = bimg.getHeight();
          Image newImg =
              new Image(0, name, name.substring(name.length() - 3),
                        width + "x" + height, readFileToByteArray(fileEntry));

          // Sauvegarde en base de données
          create(newImg);

        } else {
          System.err.println(fileEntry.getName() +
                             ": Fichier n'est pas au bon format.");
        }
      }
    } else {
      System.err.println("Le dossier images n'existe pas.");
    }
  }

  @SuppressWarnings("deprecation")
  @Override
  public Optional<Image> retrieve(final int id) {

    if (images.get(id) != null) {
      String query = "SELECT name, format, size, img FROM images WHERE id = ?";
      Image img = jdbcTemplate.queryForObject(
          query, new Object[] {id},
          (rs, rowNum)
              -> new Image(id, rs.getString("name"), rs.getString("format"),
                           rs.getString("size"), rs.getBytes("img")));

      return Optional.of(img);
    }
    return Optional.empty();
  }

  @Override
  public List<Image> retrieveAll() {
    String query = "SELECT id, name, format, size, img FROM images";
    return jdbcTemplate.query(
        query,
        (rs, rowNum)
            -> new Image(rs.getInt("id"), rs.getString("name"),
                         rs.getString("format"), rs.getString("size"),
                         rs.getBytes("img")));
  }

  @Override
  public void create(final Image img) {
    if (!images.containsKey(img.getId())) {

      System.out.println("LOOGOGGGOGOOG");

      String insertQuery =
          "INSERT INTO images (name, img, size, format) VALUES (?, ?, ?, ?)";

      jdbcTemplate.update(insertQuery, img.getName(), img.getImage(),
                          img.getSize(), img.getFormat());

      images.put(img.getId(), img);
    }
  }

  @Override
  public void delete(final Image img) {
    jdbcTemplate.update("DELETE img FROM images WHERE id = ?", img.getId());
    images.remove(img.getId());
  }

  @Override
  public void update(Image t, String[] params) {
    throw new UnsupportedOperationException("Unimplemented method 'update'");
  }
}