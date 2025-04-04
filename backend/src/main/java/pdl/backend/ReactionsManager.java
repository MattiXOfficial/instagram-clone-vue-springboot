package pdl.backend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ReactionsManager {

  public ReactionsManager() {
  }

  /*
   * Add like to a post.
   */
  public void addLike(ImageDao imageDao, int id) {
    String insertQuery = "UPDATE images_reactions SET likes_count = likes_count + 1 WHERE id = ?";
    imageDao.getConn().update(insertQuery, id);
  }

  /*
   * Remove like from a post.
   */
  public void removeLike(ImageDao imageDao, int id) {

    // Check if the number of like will be under 0.
    String checkingQuery = "SELECT likes_count FROM images_reactions WHERE id = ?";
    int likes = imageDao.getConn().queryForObject(checkingQuery, Integer.class);
    if ((likes - 1) < 0) {
      System.out.println("Impossible de dislike une photo qui n'a aucun like.");
      return;
    }
    String insertQuery = "UPDATE images_reactions SET likes_count = likes_count - 1 WHERE id = ?";
    imageDao.getConn().update(insertQuery, id);
  }

  /*
   * Get likes count of a post.
   */
  @SuppressWarnings("deprecation")
  public int getLikes(ImageDao imageDao, int id) {
    String query = "SELECT likes_count FROM images_reactions WHERE id = ?";

    try {
      return imageDao.getConn().queryForObject(query, new Object[] { id }, Integer.class);
    } catch (EmptyResultDataAccessException e) {
      return -1; // Retourne -1 si l'image n'est pas trouvée
    }
  }

  /*
   * Add comment
   */

  public void addComment(ImageDao imageDao, int id, String comment, String author) {
    String insertQuery = "UPDATE images_reactions " +
        "SET comments = COALESCE(comments, '[]'::jsonb) || jsonb_build_array(jsonb_build_object('author', ?, 'text', ?)) "
        +
        "WHERE id = ?";

    imageDao.getConn().update(insertQuery, author, comment, id);
  }

  /*
   * Get the comments of a post.
   */

  public List<Map<String, Object>> getComments(ImageDao imageDao, int imageId) {
    String sql = "SELECT comments::text FROM images_reactions WHERE id = ?";
    JdbcTemplate jdbcTemplate = imageDao.getConn();
    ObjectMapper mapper = new ObjectMapper();

    List<Map<String, Object>> results = new ArrayList<>();

    try {
      String json = jdbcTemplate.queryForObject(sql, String.class, imageId);
      JsonNode commentsNode = mapper.readTree(json);

      commentsNode.forEach(commentNode -> {
        Map<String, Object> comment = new HashMap<>();
        comment.put("author", commentNode.path("author").asText("Inconnu"));
        comment.put("text", commentNode.path("text").asText("Aucun texte"));
        results.add(comment);
      });

    } catch (Exception e) {
      // Fallback si erreur
      Map<String, Object> errorComment = new HashMap<>();
      errorComment.put("author", "Système");
      errorComment.put("text", "Erreur de chargement");
      results.add(errorComment);
    }

    return results;
  }

  public boolean removeAllComments(ImageDao imageDao, int imageId) {
    String updateQuery = "UPDATE images_reactions SET comments = '[]'::jsonb WHERE id = ?";
    int rowsAffected = imageDao.getConn().update(updateQuery, imageId);
    return rowsAffected > 0;
  }

}