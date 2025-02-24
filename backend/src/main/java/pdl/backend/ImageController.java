package pdl.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RestController
public class ImageController {

  @Autowired private ObjectMapper mapper;

  private final ImageDao imageDao;

  @Autowired
  public ImageController(ImageDao imageDao) {
    this.imageDao = imageDao;
  }

  public BufferedImage byteArrayToImage(byte[] imageBytes, String format,
                                        String outputPath) throws IOException {
    try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
      BufferedImage image = ImageIO.read(bais);
      if (image != null) {
        File outputFile = new File(outputPath);
        ImageIO.write(image, format, outputFile);
        System.out.println("Image créée avec succès : " + outputPath);

        return image;
      } else {
        System.err.println(
            "Erreur : Impossible de convertir les bytes en image.");
      }
      return null;
    }
  }

  // affichage de l'image avec imagedao en fonction de son id dasn img dao et
  // non pas avec le nom de l'image
  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET,
                  produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?>
  getImage(@PathVariable("id") int id) throws IOException {
    if (imageDao.retrieve(id).isPresent()) {
      byte[] imageData = imageDao.retrieve(id).get().getImage();
      System.out.println("BYTE IMG: " + imageData);
      return ResponseEntity.ok()
          .contentType(MediaType.IMAGE_JPEG)
          .body(byteArrayToImage(imageData, ".jpg", "/images"));
    } else {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  // suppresion d'une image en fonction de l'id : curl -X
  // DELETE"http://localhost:8181/images/1" -I
  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") int id) {

    if (imageDao.retrieve(id).isPresent()) {
      Image img = imageDao.retrieve(id).get();
      imageDao.delete(img);
      return new ResponseEntity<>(HttpStatus.ACCEPTED);
    } else {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  // ajout image : curl -X POST -F
  // "file=@/net/cremi/arvoisin/Bureau/l3/projetdev/backend/src/main/resources/toad.jpg"
  // "http://localhost:4000/images"
  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file,
                                    RedirectAttributes redirectAttributes)
      throws IOException {
    if (!file.getContentType().equals(MimeTypeUtils.IMAGE_JPEG_VALUE)) {
      return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
          .body("Seuls les fichiers JPEG sont autorisés.");
    }

    // Création de l'objet Image avec id=0 (il sera auto-généré en BD)
    String name = file.getOriginalFilename();
    BufferedImage bimg = ImageIO.read(file.getInputStream());
    int width = bimg.getWidth();
    int height = bimg.getHeight();
    Image newImg = new Image(0, name, name.substring(name.length() - 3),
                             width + "x" + height, file.getBytes());

    // Sauvegarde en base de données
    imageDao.create(newImg);

    return ResponseEntity.status(HttpStatus.CREATED)
        .body("Image ajoutée avec succès.");
  }

  // affichage la liste des images avec mapper et des nodes
  @RequestMapping(value = "/images", method = RequestMethod.GET,
                  produces = "application/json; charset=UTF-8")
  @ResponseBody
  public ArrayNode
  getImageList() {
    ArrayNode nodes = mapper.createArrayNode();
    List<Image> allImages = imageDao.retrieveAll();
    for (Image image : allImages) {
      ObjectNode node = mapper.createObjectNode();
      node.put("name", image.getName());
      node.put("id", image.getId());
      node.put("size", image.getSize());
      node.put("format", image.getFormat());
      nodes.add(node);
    }
    return nodes;
  }
}