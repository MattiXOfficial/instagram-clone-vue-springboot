package pdl.backend;

import java.util.List;
import java.util.Map;

import org.springframework.dao.EmptyResultDataAccessException;

public class ReactionsManager {

  public ReactionsManager() {}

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
  public void addComment(ImageDao imageDao, int id, String comment, String author) {
    String insertQuery = "UPDATE images_reactions SET comments = comments || jsonb_build_object('author', ?, 'text', ?) WHERE id = ?";
    imageDao.getConn().update(insertQuery, id);
  }

  /*
   * Get the comments of a post.
   */

  public List<Map<String, Object>> getComments(ImageDao imageDao, int imageId) {
    String sql = "SELECT comments FROM images_reactions WHERE image_id = ?";
    return imageDao.getConn().queryForList(sql, imageId);
  }
}