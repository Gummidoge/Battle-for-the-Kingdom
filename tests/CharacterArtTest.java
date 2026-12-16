import javax.imageio.ImageIO;
import java.io.File;
import java.awt.image.BufferedImage;

/** Runs headlessly in CI to verify the six real illustrated character assets. */
public class CharacterArtTest {
    public static void main(String[] args) throws Exception {
        for (int player = 1; player <= 2; player++) {
            for (String character : new String[] {"warrior", "archer", "mage"}) {
                String path = "assets/characters/p" + player + "-" + character + ".png";
                BufferedImage image = ImageIO.read(new File(path));
                if (image == null || image.getWidth() < 150 || image.getHeight() < 150)
                    throw new AssertionError("Missing or invalid character art: " + path);
                System.out.println("PASS: " + path + " (" + image.getWidth() + "x" + image.getHeight() + ")");
            }
        }
    }
}
