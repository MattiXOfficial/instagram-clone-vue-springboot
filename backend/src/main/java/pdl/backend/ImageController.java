package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

  // get reactions (like & comments)
  @RequestMapping(value = "/images/{id}/reactions", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ResponseEntity<?> getImageReactions(@PathVariable("id") int id) throws IOException {
    final ObjectNode responseNode = mapper.createObjectNode();

    // Récupérer l'image
    Image img = imageDao.retrieve(id).orElse(null);
    if (img == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Image not found"));
    }

    // Récupérer le nombre de likes
    int likesCount = imageDao.getReactionsManager().getLikes(imageDao, id);

    // Ajouter le nombre de likes et les informations de l'image
    responseNode.put("id", img.getId());
    responseNode.put("name", img.getName());
    responseNode.put("likes_count", likesCount);

    // Récupérer les commentaires
    List<Map<String, Object>> comments = imageDao.getReactionsManager().getComments(imageDao, id);

    // Ajout d'un log pour voir le contenu brut des commentaires récupérés
    System.out.println("Commentaires récupérés : " + comments);

    // Ajouter les commentaires à la réponse
    ArrayNode commentsArray = mapper.createArrayNode();
    for (Map<String, Object> comment : comments) {
      ObjectNode commentNode = mapper.createObjectNode();

      // Extraction des valeurs avec des castings explicites
      String author = (String) comment.get("author");
      String text = (String) comment.get("text");

      // Ajout des valeurs dans le node de réponse
      commentNode.put("author", author != null ? author : "Inconnu"); // Valeur par défaut si author est null
      commentNode.put("text", text != null ? text : "Aucun texte"); // Valeur par défaut si text est null
      commentsArray.add(commentNode);
    }

    responseNode.set("comments", commentsArray);

    return ResponseEntity.ok(responseNode);
  }

  // add like
  @RequestMapping(value = "/images/{id}/reactions_addlike", method = RequestMethod.GET)
  public ResponseEntity<?> addImageLike(@PathVariable("id") int id) throws IOException {

    Image img = imageDao.retrieve(id).get();
    img.addLike();
    imageDao.getReactionsManager().addLike(imageDao, id);

    return new ResponseEntity<>(HttpStatus.OK);
  }

  // remove like
  @RequestMapping(value = "/images/{id}/reactions_removelike", method = RequestMethod.GET)
  public ResponseEntity<?> removeImageLike(@PathVariable("id") int id) throws IOException {

    Image img = imageDao.retrieve(id).get();
    img.removeLike();
    imageDao.getReactionsManager().removeLike(imageDao, id);

    return new ResponseEntity<>(HttpStatus.OK);
  }

  // add comment
  @RequestMapping(value = "/images/{id}/reactions_addcomment", method = RequestMethod.POST)
  public ResponseEntity<?> addComment(@RequestBody Map<String, String> body,
      @PathVariable("id") int id) throws IOException {

    String comment = body.get("comment"); // commentaire du body
    String author = body.get("author"); // auteur du commentaire

    if (comment == null || author == null) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body("Le commentaire et l'auteur sont requis.");
    }

    imageDao.getReactionsManager().addComment(imageDao, id, comment, author);

    return ResponseEntity.status(HttpStatus.OK)
        .body("Commentaire ajouté avec succès.");
  }

  // remove comment
  @RequestMapping(value = "/images/{id}/reactions_removecomment", method = RequestMethod.POST)
  public ResponseEntity<?> removeAllComments(
      @PathVariable("id") int id) {
    boolean removed = imageDao.getReactionsManager().removeAllComments(imageDao, id);
    if (removed) {
      return ResponseEntity.ok("Tous les commentaires ont été supprimés avec succès.");
    } else {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body("Aucun commentaire trouvé pour l'image spécifiée.");
    }
  }

  // besoin 9
  @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ResponseEntity<?> getSimilarImages(
      @PathVariable("id") int id,
      @RequestParam("number") int number,
      @RequestParam("descriptor") String descriptor) throws IOException {

    if (!descriptor.equals("histogram_3d") && !descriptor.equals("histogram_2d") && !descriptor.equals("combined")) {
      ObjectNode errorNode = mapper.createObjectNode();
      errorNode.put("error", "Bad descriptor. Must be 'histoRGB' or 'histoTeinteSaturation' or 'combined'.");
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorNode);
    }
    Image queryImage = imageDao.retrieve(id).get();
    if (queryImage == null) {
      ObjectNode errorNode = mapper.createObjectNode();
      errorNode.put("error", "Image not found");
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorNode);
    }

    final ArrayNode nodes = mapper.createArrayNode();

    // Récupérer les images similaires
    List<Map<String, Object>> similarImages = HistogramManager.getNeighborsFromTarget(imageDao, id, descriptor, number);

    // Ajouter les informations des images similaires à la réponse
    for (Map<String, Object> images : similarImages) {

      int image = (int) images.get("id");
      Image img = imageDao.retrieve(image).get();

      ObjectNode node = mapper.createObjectNode();
      node.put("name", img.getName());
      node.put("id", img.getId());
      node.put("size", img.getSize());
      node.put("format", img.getFormat());
      node.put("score", String.valueOf(images.get("score")));
      nodes.add(node);
    }

    return ResponseEntity.ok(nodes);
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