package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
public class ImageDao implements Dao<Image>, InitializingBean {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  public ImageDao() {
  }

  public byte[] readFileToByteArray(File file) throws IOException {
    byte[] bytesArray = new byte[(int) file.length()];
    try (InputStream inputStream = new FileInputStream(file)) {
      inputStream.read(bytesArray);
    }
    return bytesArray;
  }

  @Override
  public void afterPropertiesSet() throws Exception {
    // Drop table
    jdbcTemplate.execute("DROP TABLE IF EXISTS image_descriptors");
    jdbcTemplate.execute("DROP TABLE IF EXISTS images");

    // Create table
    this.jdbcTemplate.execute(
        "CREATE TABLE IF NOT EXISTS images (id bigserial PRIMARY KEY, name character varying(255), img bytea NOT NULL, size character varying(255), format character varying(255))");

    this.jdbcTemplate.execute(
        "CREATE TABLE IF NOT EXISTS image_descriptors (id SERIAL PRIMARY KEY, image_id INT REFERENCES images(id) ON DELETE CASCADE, histogram_2D VECTOR(256), histogram_3D VECTOR(768),UNIQUE(image_id) );");

    // récupérer le dossier images
    File folder_images = new File("../images");
    if (folder_images.isDirectory()) {
      for (final File fileEntry : folder_images.listFiles()) {
        // ajout des fichiers dans la bdd
        if (fileEntry.getName().contains("jpg") ||
            fileEntry.getName().contains("png")) {

          String name = fileEntry.getName();
          BufferedImage bimg = ImageIO.read(fileEntry.getAbsoluteFile());
          int width = bimg.getWidth();
          int height = bimg.getHeight();
          Image newImg = new Image(0, name, name.substring(name.length() - 3),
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
    String query = "SELECT name, format, size, img FROM images WHERE id = ?";

    try {
      Image img = jdbcTemplate.queryForObject(
          query, new Object[] { id },
          (rs, rowNum) -> new Image(id, rs.getString("name"), rs.getString("format"),
              rs.getString("size"), rs.getBytes("img")));

      return Optional.of(img);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public List<Image> retrieveAll() {
    String query = "SELECT id, name, format, size, img FROM images";
    return jdbcTemplate.query(
        query,
        (rs, rowNum) -> new Image(rs.getInt("id"), rs.getString("name"),
            rs.getString("format"), rs.getString("size"),
            rs.getBytes("img")));
  }

  @SuppressWarnings("deprecation")
  private int getImageIdByName(String imageName) {
    String query = "SELECT id FROM images WHERE name = ?";

    try {
      return jdbcTemplate.queryForObject(query, new Object[] { imageName }, Integer.class);
    } catch (EmptyResultDataAccessException e) {
      return -1; // Retourne -1 si l'image n'est pas trouvée
    }
  }

  @Override
  public void create(final Image img) {

    String insertQuery = "INSERT INTO images (name, img, size, format) VALUES (?, ?, ?, ?)";

    String insertDescriptorQuery = "INSERT INTO image_descriptors (image_id, histogram_2d, histogram_3d) VALUES (?, ?, ?)";

    jdbcTemplate.update(insertQuery, img.getName(), img.getImage(), img.getSize(), img.getFormat());

    // Conversion image en byte -> bufferedImage
    ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(img.getImage());

    try {
      BufferedImage image = ImageIO.read(byteArrayInputStream);
      float[] histo2d = HistogramManager.computeHistogram2D(image);
      float[] histo3d = HistogramManager.computeHistogram3D(image);
      img.histogram_2D = histo2d;
      img.histogram_3D = histo3d;
      jdbcTemplate.update(insertDescriptorQuery, getImageIdByName(img.getName()), histo2d, histo3d);
    } catch (IOException e) {
      System.out.println("Erreur lors de l'ajout des histogrammes de l'image " + img.getName());
    }
  }

  @Override
  public void delete(final Image img) {
    jdbcTemplate.update("DELETE FROM images WHERE id = ?", img.getId());

    File file = new File("./images/" + img.getName());
    file.delete();
  }

  @Override
  public void update(Image t, String[] params) {
    throw new UnsupportedOperationException("Unimplemented method 'update'");
  }

  public JdbcTemplate getConn() {
    return jdbcTemplate;
  }

  class ImageDistance {
    int imageId;
    double distance;
  
    ImageDistance(int imageId, double distance) {
      this.imageId = imageId;
      this.distance = distance;
    }
  
    public int getImageId() {
      return imageId;
    }
  
    public double getDistance() {
      return distance;
    }
  }
}