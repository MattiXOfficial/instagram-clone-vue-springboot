package pdl;

import java.awt.image.BufferedImage;

import pdl.backend.HistogramManager;

public enum DescriptorType {

    HISTOGRAM_2D("histogram_2d") {

      @Override
      public float[] compute(BufferedImage img) {
        return HistogramManager.computeHistogram2D(img);
      }   

    },
    HISTOGRAM_3D("histogram_3d"){

      @Override
      public float[] compute(BufferedImage img) {
        return HistogramManager.computeHistogram3D(img);
      }
    };

    public abstract float[] compute(BufferedImage image);

    private String type;

    DescriptorType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}