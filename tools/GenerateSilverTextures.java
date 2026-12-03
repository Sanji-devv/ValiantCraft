import java.awt.Color;
import java.awt.Polygon;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class GenerateSilverTextures {
    private static final Color SHADOW = new Color(0x6B707A);
    private static final Color BASE = new Color(0x9EA4B0);
    private static final Color HIGHLIGHT = new Color(0xD4DAE6);
    private static final Color GLEAM = new Color(0xF5F8FF);
    private static final Path TEXTURES = Path.of("src", "main", "resources", "assets", "valiantcraft", "textures");

    private static void write(String type, String name, BufferedImage image) throws Exception {
        Path output = TEXTURES.resolve(type).resolve(name + ".png");
        Files.createDirectories(output.getParent());
        if (!ImageIO.write(image, "png", output.toFile())) {
            throw new IllegalStateException("PNG encoder unavailable for " + output);
        }
    }

    private static BufferedImage ore(boolean deepslate) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Color[] veins = {SHADOW, BASE, HIGHLIGHT, GLEAM};
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int noise = Math.floorMod(x * 29 + y * 47 + x * y * 11, 25);
                int grey = (deepslate ? 38 : 105) + noise;
                image.setRGB(x, y, new Color(grey, grey, grey + (deepslate ? 2 : 0)).getRGB());
                if ((x >= 2 && x <= 5 && y >= 2 && y <= 5)
                        || (x >= 9 && x <= 12 && y >= 4 && y <= 7)
                        || (x >= 4 && x <= 7 && y >= 10 && y <= 13)
                        || (x >= 11 && x <= 13 && y >= 11 && y <= 13)) {
                    image.setRGB(x, y, veins[Math.floorMod(x * 3 + y * 7, veins.length)].getRGB());
                }
            }
        }
        return image;
    }

    private static BufferedImage block() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                Color color = x == 0 || y == 0 ? SHADOW : x == 1 || y == 1 ? GLEAM
                        : x == 15 || y == 15 ? SHADOW : (x + y) % 7 == 0 ? HIGHLIGHT : BASE;
                image.setRGB(x, y, color.getRGB());
            }
        }
        return image;
    }

    private static BufferedImage item(String name) {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        if (name.equals("silver_ingot")) {
            g.setColor(SHADOW);
            g.fillPolygon(new Polygon(new int[]{3, 5, 14, 12}, new int[]{8, 4, 4, 12}, 4));
            g.setColor(BASE);
            g.fillPolygon(new Polygon(new int[]{3, 5, 13, 11}, new int[]{8, 5, 5, 9}, 4));
            g.setColor(HIGHLIGHT);
            g.drawLine(5, 5, 13, 5);
            g.setColor(GLEAM);
            g.drawLine(6, 6, 10, 6);
        } else if (name.equals("raw_silver")) {
            g.setColor(SHADOW);
            g.fillPolygon(new Polygon(new int[]{2, 4, 8, 12, 14, 11, 5, 2},
                    new int[]{10, 5, 3, 5, 9, 13, 13, 10}, 8));
            g.setColor(BASE);
            g.fillPolygon(new Polygon(new int[]{3, 6, 9, 13, 10, 5},
                    new int[]{9, 5, 4, 9, 11, 12}, 6));
            g.setColor(HIGHLIGHT);
            g.fillRect(6, 5, 3, 2);
            g.setColor(GLEAM);
            g.fillRect(7, 5, 1, 1);
        } else {
            g.setColor(SHADOW);
            g.fillRect(4, 5, 8, 7);
            g.fillRect(6, 3, 5, 2);
            g.setColor(BASE);
            g.fillRect(5, 5, 6, 5);
            g.setColor(HIGHLIGHT);
            g.fillRect(6, 4, 4, 2);
            g.setColor(GLEAM);
            g.fillRect(6, 5, 2, 1);
        }
        g.dispose();
        return image;
    }

    public static void main(String[] args) throws Exception {
        write("block", "silver_ore", ore(false));
        write("block", "deepslate_silver_ore", ore(true));
        write("block", "silver_block", block());
        for (String name : new String[]{"raw_silver", "silver_ingot", "silver_nugget"}) {
            write("item", name, item(name));
        }
    }
}
