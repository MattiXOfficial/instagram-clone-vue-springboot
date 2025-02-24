package pdl.backend;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

@Repository
public class ImageDao implements Dao<Image> {

  private final Map<Long, Image> images = new HashMap<>();

  public ImageDao() {
    final ClassPathResource imgFile = new ClassPathResource("test.jpg");
    byte[] fileContent;
    try {
      fileContent = Files.readAllBytes(imgFile.getFile().toPath());
      Image img = new Image("test.jpg", fileContent);
      images.put(img.getId(), img);
    } catch (final IOException e) {
      e.printStackTrace();
    }
  }

  @Override
  public Optional<Image> retrieve(final long id) {
    if (images.get(id)!=null){
      return Optional.of(images.get(id));
    }
    return Optional.empty();
  }

  @Override
  public List<Image> retrieveAll() {
    List<Image> listimg = new ArrayList<Image>(); //creation d'une liste d'image de type Image
    for (Image img : images.values()) {
      listimg.add(img);
  }
  return listimg;
}

  @Override
  public void create(final Image img) {
    if (!images.containsKey(img.getId())) {
      images.put(img.getId(), img);
  }
}

  @Override
  public void update(final Image img, final String[] params) {
    // Not used
  }

  @Override
  public void delete(final Image img) {
    images.remove(img.getId());
  }
}
