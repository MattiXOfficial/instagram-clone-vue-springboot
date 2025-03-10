package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@RestController
public class ImageController {

  @Autowired
  private ObjectMapper mapper;

  private final ImageDao imageDao;

  public ImageController(ImageDao imageDao) {
    this.imageDao = imageDao;
  }

  public byte[] readFileToByteArray(File file) throws IOException {
    byte[] bytesArray = new byte[(int) file.length()];
    try (InputStream inputStream = new FileInputStream(file)) {
      inputStream.read(bytesArray);
    }
    return bytesArray;
  }

  // affichage de l'image avec imagedao en fonction de son id dasn img dao et
  // non pas avec le nom de l'image
  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage(@PathVariable("id") int id) throws IOException {

    if (imageDao.retrieve(id).isPresent()) {
      Image image = imageDao.retrieve(id).get();

      File folder_images = new File("../images");
      if (folder_images.isDirectory()) {
        File file = new File("../images/" + image.getName());
        return ResponseEntity.ok()
            .contentType(image.getType())
            .body(readFileToByteArray(file));
      }
    }

    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
  }

  // suppresion d'une image en fonction de l'id : curl -X
  // DELETE"http://localhost:8181/images/1" -I
  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") int id) {

    if (imageDao.retrieve(id).isPresent()) {
      Image img = imageDao.retrieve(id).get();
      imageDao.delete(img);
      return new ResponseEntity<>(HttpStatus.OK);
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
    if (!file.getContentType().equals(MimeTypeUtils.IMAGE_JPEG_VALUE) &&
        !file.getContentType().equals(MimeTypeUtils.IMAGE_PNG_VALUE)) {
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

    File folder = new File("../images");

    File destinationFile = new File(folder, name);
    try (FileOutputStream fos = new FileOutputStream(destinationFile)) {
      fos.write(file.getBytes());
    }

    return ResponseEntity.status(HttpStatus.CREATED)
        .body("Image ajoutée avec succès.");
  }

  // besoin 9
  @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
  public ResponseEntity<ArrayNode> getSimilarImage(@PathVariable("id") int id,
      @RequestParam("number") int N,
      @RequestParam("descriptor") String descriptor) {
    final ArrayNode nodes = mapper.createArrayNode();
    try {
      // Récupérer les images similaires
      List<Integer> similarImages = imageDao.findSimilarImages(id, descriptor, N);

      // Ajouter les informations des images similaires à la réponse
      for (Integer imageID : similarImages) {
        Image image = imageDao.retrieve(imageID).get();

        ObjectNode node = mapper.createObjectNode();
        node.put("name", image.getName());
        node.put("id", image.getId());
        node.put("size", image.getSize());
        node.put("format", image.getFormat());
        nodes.add(node);
      }

      return ResponseEntity.ok(nodes); // Retourner la réponse avec les images similaires
    } catch (SQLException e) {
      e.printStackTrace();
      // En cas d'erreur, on retourne un statut HTTP 500 avec un message d'erreur
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(null);
    }
  }

  // affichage la liste des images avec mapper et des nodes
  @RequestMapping(value = "/images", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ArrayNode getImageList() {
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