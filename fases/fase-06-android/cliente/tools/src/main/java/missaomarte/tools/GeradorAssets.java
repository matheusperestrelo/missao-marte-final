package missaomarte.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import missaomarte.gdx.catalogo.Imagem;
import missaomarte.gdx.catalogo.Som;

/** Gera todas as imagens, os sons e o CREDITOS.md numa pasta (por padrão, core/assets). */
public final class GeradorAssets {

    private GeradorAssets() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            System.err.println("uso: GeradorAssets <pasta de saída> [pasta res do android]");
            System.exit(1);
        }
        System.setProperty("java.awt.headless", "true");
        Path pasta = Paths.get(args[0]);
        gerar(pasta);
        if (args.length == 2) {
            GeradorIcone.gravar(Paths.get(args[1]));
            System.out.println("Ícones gerados em " + args[1]);
        }
        System.out.println("Assets gerados em " + pasta);
    }

    /** (Re)escreve todos os arquivos do catálogo e os créditos em {@code pasta}. */
    public static void gerar(Path pasta) throws IOException {
        System.setProperty("java.awt.headless", "true");
        Files.createDirectories(pasta);
        for (Imagem imagem : Imagem.values()) {
            GeradorImagens.gravar(imagem, pasta);
        }
        for (Som som : Som.values()) {
            GeradorSons.gravar(som, pasta);
        }
        Files.writeString(pasta.resolve("CREDITOS.md"), creditos(), StandardCharsets.UTF_8);
    }

    static String creditos() {
        StringBuilder texto = new StringBuilder();
        texto.append("# Créditos dos assets\n\n");
        texto.append("Todas as imagens e sons deste jogo foram gerados por programa próprio ")
                .append("(módulo `tools`), sem arte ou áudio de terceiros.\n\n");
        texto.append("Para gerá-los de novo, na pasta da fase:\n\n");
        texto.append("```\n./gradlew :tools:gerarAssets\n```\n\n");
        texto.append("## Imagens\n\n");
        for (Imagem imagem : Imagem.values()) {
            texto.append("- `").append(imagem.caminho()).append("`\n");
        }
        texto.append("\n## Sons\n\n");
        for (Som som : Som.values()) {
            texto.append("- `").append(som.caminho()).append("`\n");
        }
        return texto.toString();
    }
}
