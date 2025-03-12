package pdl.backend;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import com.pgvector.PGvector;

public class HistogramManager {

  // Histogramme 2D (Teinte/Saturation) avec 256 bins
  public static float[] computeHistogram2D(BufferedImage image) {
    float[] histogram = new float[256];
    Arrays.fill(histogram, 0);

    int width = image.getWidth();
    int height = image.getHeight();

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        Color color = new Color(image.getRGB(x, y));
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        int bin = (int) (hsb[0] * 255); // Teinte en 256 bins
        histogram[bin]++;
      }
    }

    // Normalisation
    for (int i = 0; i < histogram.length; i++) {
      histogram[i] /= (width * height);
    }

    return histogram;
  }

  // Histogramme 3D (RGB) avec 256 bins x 3 pour chaque canal de couleur
  public static float[] computeHistogram3D(BufferedImage image) {
    float[] histogram = new float[768];
    Arrays.fill(histogram, 0);

    int width = image.getWidth();
    int height = image.getHeight();

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        Color color = new Color(image.getRGB(x, y));
        int r = color.getRed();
        int g = 256 + color.getGreen();
        int b = 512 + color.getBlue();

        histogram[r]++;
        histogram[g]++;
        histogram[b]++;
      }
    }

    // Normalisation
    for (int i = 0; i < histogram.length; i++) {
      histogram[i] /= (width * height);
    }

    return histogram;
  }

  /**
   * 
   * @param imageId
   * @param descriptorType histogram_3d / histogram_2d
   * @param N
   * @return
   * @throws SQLException
   */
  public static List<Map<String, Object>> getNeighborsFromTarget(ImageDao imageDao, int id, String descriptorType, int N) throws IOException {

    float[] target;
    ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageDao.retrieve(id).get().getImage());
    BufferedImage image = ImageIO.read(byteArrayInputStream);
    
    if (descriptorType.equalsIgnoreCase("histogram_2d")) {  
      target = computeHistogram2D(image);
    } else if (descriptorType.equalsIgnoreCase("histogram_3d")) {
      target = computeHistogram3D(image);
    } else { // combined
      target = computeHistogram3D(image);
    }

    Object[] neighborParam = new Object[] { new PGvector(target) };

    /*List<Map<String, Object>> rows = imageDao.getConn().queryForList("SELECT * FROM image_descriptors ORDER BY " + descriptorType + " <-> ? AS distance LIMIT " + N, neighborParam);*/
    List<Map<String, Object>> rows = imageDao.getConn().queryForList(
        "SELECT image_id, " + descriptorType + " <-> ? AS distance FROM image_descriptors ORDER BY distance LIMIT " + N, 
        neighborParam
    );

    // score de similarité
    List<Map<String, Object>> results = new ArrayList<>();
    
    for (Map<String, Object> row : rows) {
        Map<String, Object> result = new HashMap<>();
        int neighborId = (int) row.get("image_id");
        double distance = (double) row.get("distance");

        // between [0, 1]
        double score = 1.0 / (1.0 + distance);
        // convert to percent
        int percent = (int) (score * 100);
        
        result.put("id", neighborId);
        result.put("score", percent);
        results.add(result);
    }

    return results;
  }
}