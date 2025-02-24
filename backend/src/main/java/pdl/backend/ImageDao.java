package pdl.backend;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ImageDao implements Dao<Image> {

  private final Map<Integer, Image> images = new HashMap<>();
  @Autowired private JdbcTemplate jdbcTemplate;

  public ImageDao() {
    /*final ClassPathResource imgFile = new ClassPathResource("test.jpg");
    byte[] fileContent;
    try {
      fileContent = Files.readAllBytes(imgFile.getFile().toPath());
      Image img = new Image("test.jpg", fileContent);
      images.put(img.getId(), img);
    } catch (final IOException e) {
      e.printStackTrace();
    }*/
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

  public byte[] readFileToByteArray(File file) throws IOException {
    byte[] bytesArray = new byte[(int)file.length()];
    try (InputStream inputStream = new FileInputStream(file)) {
      inputStream.read(bytesArray);
    }
    return bytesArray;
  }

  @Override
  public void create(final Image img) {
    if (!images.containsKey(img.getId())) {

      String insertQuery =
          "INSERT INTO images (name, img, size, format) VALUES (?, ?, ?, ?)";

      jdbcTemplate.update(insertQuery, img.getName(), img.getImage(),
                          img.getSize(), img.getFormat());

      images.put(img.getId(), img);
    }
  }

  @Override
  public void update(final Image img, final String[] params) {
    // Not used
  }

  @Override
  public void delete(final Image img) {
    jdbcTemplate.update("DELETE img FROM images WHERE id = ?", img.getId());
    images.remove(img.getId());
  }
}