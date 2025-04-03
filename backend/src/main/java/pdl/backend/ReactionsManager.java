package pdl.backend;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.dao.EmptyResultDataAccessException;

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
  public void addComment(ImageDao imageDao, int id, String comment) {
    String insertQuery = "UPDATE images_reactions " +
        "SET comments = COALESCE(comments, '[]'::jsonb) || jsonb_build_array(jsonb_build_object('author', 'Matthieu', 'text', ?)) "
        +
        "WHERE id = ?";

    imageDao.getConn().update(insertQuery, comment, id);
  }

  /*
   * Get the comments of a post.
   */

  @SuppressWarnings("unchecked")
  public List<Map<String, Object>> getComments(ImageDao imageDao, int imageId) {
    String sql = "SELECT comments FROM images_reactions WHERE id = ?";
    List<Map<String, Object>> result = imageDao.getConn().queryForList(sql, imageId);

    // Vérification de l'existence des commentaires
    if (!result.isEmpty()) {
      Map<String, Object> commentsData = result.get(0);
      String commentsJson = (String) commentsData.get("comments");

      // On suppose que la colonne 'comments' est de type JSONB et qu'on l'a sous
      // forme de texte
      try {
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map<String, Object>> commentsList = objectMapper.readValue(commentsJson, List.class);
        return commentsList;
      } catch (IOException e) {
        e.printStackTrace();
        return new ArrayList<>();
      }
    }

    return new ArrayList<>();
  }

}