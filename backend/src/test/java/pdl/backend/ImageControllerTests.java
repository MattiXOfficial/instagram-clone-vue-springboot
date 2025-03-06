package pdl.backend;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.mockito.internal.matchers.Null;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties.Io;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageControllerTests {

  @Autowired private MockMvc mockMvc;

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
  public void getImageShouldReturnNotFound() throws Exception {
    this.mockMvc.perform(get("/images/100000000"))
        .andDo(print())
        .andExpect(status().isNotFound());
  }

  @Test
  @Order(3)
  public void getImageShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(get("/images/1")).andExpect(status().isOk());
  }

  @Test
  @Order(4)
  public void deleteImagesShouldReturnMethodNotAllowed() throws Exception {
    this.mockMvc.perform(delete("/images"))
        .andDo(print())
        .andExpect(status().isMethodNotAllowed());
  }

  @Test
  @Order(5)
  public void deleteImageShouldReturnNotFound() throws Exception {
    this.mockMvc.perform(delete("/images/100"))
        .andDo(print())
        .andExpect(status().isNotFound());
  }

  @Test
  @Order(6)
  public void deleteImageShouldReturnSuccess() throws Exception {
    this.mockMvc.perform(delete("/images/1"))
        .andDo(print())
        .andExpect(status().isOk());
  }

  
  @Test
@Order(7)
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
  @Order(8)
  public void createImageShouldReturnUnsupportedMediaType() throws Exception {
    MockMultipartFile multipartFile = new MockMultipartFile(
        "file", "test.jpg", "text/plain", "Test".getBytes());
    this.mockMvc
        .perform(
            MockMvcRequestBuilders.multipart("/images").file(multipartFile))
        .andDo(print())
        .andExpect(status().isUnsupportedMediaType());
  }
}
