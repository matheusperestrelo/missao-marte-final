package missaomarte.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Confere os ícones commitados em android/res e o que o gerador produz. */
class IconeAssetsTest {

    private static final String[] DENSIDADES = {"mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"};
    private static final int[] LADOS = {48, 72, 96, 144, 192};

    private static Path pastaRes() {
        return Paths.get(System.getProperty("missaomarte.android.res"));
    }

    @Test
    void test_R3_6_icone_existe_nas_cinco_densidades_com_as_dimensoes_padrao() throws IOException {
        for (int i = 0; i < DENSIDADES.length; i++) {
            File arquivo = pastaRes().resolve("mipmap-" + DENSIDADES[i] + "/ic_launcher.png").toFile();
            assertTrue(arquivo.isFile(), "arquivo ausente: " + arquivo);
            BufferedImage lida = ImageIO.read(arquivo);
            assertNotNull(lida, "PNG ilegível: " + arquivo);
            assertEquals(LADOS[i], lida.getWidth(), DENSIDADES[i]);
            assertEquals(LADOS[i], lida.getHeight(), DENSIDADES[i]);
        }
    }

    @Test
    void test_R3_6_icone_commitado_e_igual_ao_que_o_gerador_produz() throws IOException {
        for (int i = 0; i < DENSIDADES.length; i++) {
            Path arquivo = pastaRes().resolve("mipmap-" + DENSIDADES[i] + "/ic_launcher.png");
            BufferedImage esperado = GeradorIcone.desenhar(LADOS[i]);
            BufferedImage lida = ImageIO.read(arquivo.toFile());
            for (int y = 0; y < LADOS[i]; y++) {
                for (int x = 0; x < LADOS[i]; x++) {
                    assertEquals(esperado.getRGB(x, y), lida.getRGB(x, y), arquivo + " em " + x + "," + y);
                }
            }
        }
    }

    @Test
    void test_R3_6_icone_tem_fundo_escuro_opaco_e_a_nave_no_centro() {
        BufferedImage icone = GeradorIcone.desenhar(192);
        int canto = icone.getRGB(0, 0);
        assertEquals(255, (canto >>> 24) & 0xFF);
        assertTrue(((canto >> 16) & 0xFF) < 0x40, "fundo deve ser escuro");
        assertTrue(icone.getRGB(96, 96) != canto, "o centro deve ter a nave");
    }
}
