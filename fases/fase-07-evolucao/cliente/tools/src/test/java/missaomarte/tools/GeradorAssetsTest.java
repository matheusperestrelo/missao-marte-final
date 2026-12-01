package missaomarte.tools;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import missaomarte.gdx.catalogo.Imagem;
import missaomarte.gdx.catalogo.Som;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GeradorAssetsTest {

    @Test
    void test_R2_2_gera_todas_as_imagens_do_catalogo_criando_as_pastas(@TempDir Path tmp) throws IOException {
        Path saida = tmp.resolve("nova/assets");

        GeradorAssets.gerar(saida);

        for (Imagem imagem : Imagem.values()) {
            assertTrue(saida.resolve(imagem.caminho()).toFile().isFile(), imagem.caminho());
        }
        for (Som som : Som.values()) {
            assertTrue(saida.resolve(som.caminho()).toFile().isFile(), som.caminho());
        }
    }

    @Test
    void test_R2_3_duas_execucoes_produzem_os_mesmos_pixels(@TempDir Path tmp) throws IOException {
        Path a = tmp.resolve("a");
        Path b = tmp.resolve("b");

        GeradorAssets.gerar(a);
        GeradorAssets.gerar(b);

        for (Imagem imagem : Imagem.values()) {
            assertMesmosPixels(a.resolve(imagem.caminho()), b.resolve(imagem.caminho()));
        }
        for (Som som : Som.values()) {
            assertArrayEquals(Files.readAllBytes(a.resolve(som.caminho())),
                    Files.readAllBytes(b.resolve(som.caminho())), som.caminho());
        }
    }

    @Test
    void test_R2_4_assets_commitados_sao_iguais_ao_que_o_gerador_produz(@TempDir Path tmp) throws IOException {
        GeradorAssets.gerar(tmp);

        for (Imagem imagem : Imagem.values()) {
            assertPixelsProximos(tmp.resolve(imagem.caminho()),
                    ImagensAssetsTest.pastaAssets().resolve(imagem.caminho()));
        }
        for (Som som : Som.values()) {
            assertArrayEquals(Files.readAllBytes(tmp.resolve(som.caminho())),
                    Files.readAllBytes(ImagensAssetsTest.pastaAssets().resolve(som.caminho())), som.caminho());
        }
    }

    /**
     * Diferença máxima por canal (ARGB) aceita entre o PNG commitado e o gerado nesta máquina.
     * O antialiasing do Java2D varia um pouco entre sistemas e processadores (ex.: o escudo
     * gerado em outra máquina difere em 4 pixels de borda, até 18 no alfa); mudanças reais
     * no desenho passam bem desse limite.
     */
    static final int TOLERANCIA_ENTRE_MAQUINAS = 32;

    static void assertPixelsProximos(Path esperado, Path atual) throws IOException {
        BufferedImage x = ImageIO.read(esperado.toFile());
        BufferedImage y = ImageIO.read(atual.toFile());
        assertEquals(x.getWidth(), y.getWidth(), atual.toString());
        assertEquals(x.getHeight(), y.getHeight(), atual.toString());
        for (int py = 0; py < x.getHeight(); py++) {
            for (int px = 0; px < x.getWidth(); px++) {
                int a = x.getRGB(px, py);
                int b = y.getRGB(px, py);
                for (int deslocamento = 0; deslocamento < 32; deslocamento += 8) {
                    int diferenca = Math.abs(((a >>> deslocamento) & 0xFF) - ((b >>> deslocamento) & 0xFF));
                    assertTrue(diferenca <= TOLERANCIA_ENTRE_MAQUINAS, atual + " em " + px + "," + py
                            + ": esperado " + Integer.toHexString(a) + " mas foi " + Integer.toHexString(b));
                }
            }
        }
    }

    static void assertMesmosPixels(Path esperado, Path atual) throws IOException {
        BufferedImage x = ImageIO.read(esperado.toFile());
        BufferedImage y = ImageIO.read(atual.toFile());
        assertEquals(x.getWidth(), y.getWidth(), atual.toString());
        assertEquals(x.getHeight(), y.getHeight(), atual.toString());
        for (int py = 0; py < x.getHeight(); py++) {
            for (int px = 0; px < x.getWidth(); px++) {
                assertEquals(x.getRGB(px, py), y.getRGB(px, py), atual + " em " + px + "," + py);
            }
        }
    }
}
