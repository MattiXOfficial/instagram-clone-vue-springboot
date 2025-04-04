package pdl.backend;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;


@SpringBootTest
//@Import(SecurityConfig.class)
//@WithMockUser(username = "testuser", roles = {"USER"})
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageControllerTests {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @BeforeAll
  public static void reset() {
    // reset Image class static counter
    // ReflectionTestUtils.setField(Image.class, "count", Long.valueOf(0));
  }

  @Test
  @Order(1)
  public void getImageListShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(get("/images"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON));
  }

  @Test
  @Order(2)
  public void getImageSimilarListShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(get("/images/4/similar?number=3&descriptor=histogram_3d"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    this.mockMvc.perform(get("/images/4/similar?number=5&descriptor=histogram_2d"))
        .andDo(print())
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON));
  } 

  @Test
  @Order(3)
  public void getImageShouldReturnNotFound() throws Exception {
    this.mockMvc.perform(get("/images/100000000"))
        .andDo(print())
        .andExpect(status().isNotFound());
  }

  @Test
  @Order(4)
  public void getImageShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(get("/images/1")).andExpect(status().isOk());
  }

  @Test
  @Order(5)
  public void deleteImagesShouldReturnMethodNotAllowed() throws Exception {
    this.mockMvc.perform(delete("/images"))
        .andDo(print())
        .andExpect(status().isMethodNotAllowed());
  }

  @Test
  @Order(6)
  public void deleteImageShouldReturnNotFound() throws Exception {
    this.mockMvc.perform(delete("/images/100"))
        .andDo(print())
        .andExpect(status().isNotFound());
  }

  @Test
  @Order(7)
  public void deleteImageShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(delete("/images/1"))
        .andDo(print())
        .andExpect(status().isOk());
  }

  
  @Test
@Order(8)
public void createImageShouldReturnSuccess() throws Exception {
  //code evite doublon et bug du test

  // Définir le chemin de l'image local
    Path img = Paths.get("../images/test_image_test.jpg");

    // on supprime si existe en local
    try {
        Files.deleteIfExists(img);
    } catch (IOException e) {
        System.out.println("Erreur lors de la suppression du fichier : " + e.getMessage());
    }

    // recupe list image json
    String response = this.mockMvc.perform(get("/images"))
            .andDo(print())
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

    // on cherche test_image_test.jpg dans le JSON
    ObjectMapper objectMapper = new ObjectMapper();
    List<Map<String, Object>> images = objectMapper.readValue(response, List.class);

    // filtre avec name:test_image_test.jpg
    Optional<Map<String, Object>> imageToDeleteOpt = images.stream()
            .filter(image -> "test_image_test.jpg".equals(image.get("name")))
            .findFirst();

    // test si img existe
    if (imageToDeleteOpt.isPresent()) {
        Map<String, Object> imageToDelete = imageToDeleteOpt.get();
        Integer imageId = (Integer) imageToDelete.get("id");

        // on supprim avec delete 
        this.mockMvc.perform(delete("/images/" + imageId))
                .andDo(print())
                .andExpect(status().isOk());
    } else {
        System.out.println("Image 'test_image_test.jpg' non trouvée dans la base de données.");
    }

    //code de base pour tester juste si on peut creer une image
    final ClassPathResource imgFile = new ClassPathResource("test.jpg");
    MockMultipartFile multipartFile = new MockMultipartFile(
            "file", "test_image_test.jpg", "image/jpeg", imgFile.getInputStream());

    this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile))
            .andDo(print())
            .andExpect(status().isCreated());
}

  
  @Test
  @Order(9)
  public void createImageShouldReturnUnsupportedMediaType() throws Exception {
    MockMultipartFile multipartFile = new MockMultipartFile(
        "file", "test.jpg", "text/plain", "Test".getBytes());
    this.mockMvc
        .perform(
            MockMvcRequestBuilders.multipart("/images").file(multipartFile))
        .andDo(print())
        .andExpect(status().isUnsupportedMediaType());
  }

  @Test
  @Order(10)
  public void getImageReactionsSuccess() throws Exception {

      this.mockMvc.perform(get("/images/1/reactions"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.id").exists())
              .andExpect(jsonPath("$.name").exists())
              .andExpect(jsonPath("$.likes_count").exists())
              .andExpect(jsonPath("$.comments").isArray());
  }

  @Test
  @Order(11)
  public void getImageReactionsImageNotFound() throws Exception {

      int invalidImageId = 99999;

      this.mockMvc.perform(get("/images/" + invalidImageId + "/reactions"))
              .andExpect(status().isNotFound()) 
              .andExpect(jsonPath("$.error").value("Image not found"));
  }

  @Test
  @Order(11)   
  public void addCommentAndLikeToAnImage() throws Exception {
    // add like
    this.mockMvc.perform(get("/images/2/reactions_addlike"))
            .andDo(print())
            .andExpect(status().isOk());
    // remove this like
    this.mockMvc.perform(get("/images/2/reactions_removelike"))
            .andDo(print())
            .andExpect(status().isOk());

    // add comment

    Map<String, String> commentData = new HashMap<>();
    commentData.put("comment", "Superbe photo !");
    commentData.put("author", "John Doe");

    this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images/1/reactions_addcomment")
    .contentType(MediaType.APPLICATION_JSON)
    .content(objectMapper.writeValueAsString(commentData)))
    .andDo(print())
    .andExpect(status().isOk())
    .andExpect(content().string("Commentaire ajouté avec succès."));

    // remove comment
    this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images/1/reactions_removecomment")
    ).andDo(print())
    .andExpect(status().isOk());
  }
}