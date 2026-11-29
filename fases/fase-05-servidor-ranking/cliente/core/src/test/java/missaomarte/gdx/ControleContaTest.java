package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.Sessao;
import missaomarte.application.servidor.UsuarioCriado;
import missaomarte.gdx.ControleConta.Estado;
import missaomarte.gdx.FormularioConta.Modo;

class ControleContaTest {

    private final ServidorFalso servidor = new ServidorFalso();
    private final ContaAtual conta = new ContaAtual();
    private final ControleConta controle = new ControleConta(servidor, conta);

    private void preencher(String nome, String senha) {
        for (char c : nome.toCharArray()) {
            controle.caractere(c);
        }
        controle.trocarCampo();
        for (char c : senha.toCharArray()) {
            controle.caractere(c);
        }
    }

    @Test
    @DisplayName("entrar com sucesso guarda a sessão e conclui")
    void entrarComSucesso() {
        preencher("Ana", "senha123");

        controle.confirmar();
        assertEquals(Estado.ENVIANDO, controle.estado());
        assertEquals(Optional.of(ControleConta.ENTRANDO), controle.mensagem());
        assertEquals(List.of("entrar Ana senha123"), servidor.chamadas);

        servidor.responderLogin(Resposta.sucesso(new Sessao("Ana", "tok")));

        assertEquals(Estado.CONCLUIDO, controle.estado());
        assertTrue(conta.logado());
        assertEquals(Optional.of("Ana"), conta.nome());
    }

    @Test
    @DisplayName("login recusado mostra o motivo, apaga a senha e deixa tentar de novo")
    void loginRecusado() {
        preencher("Ana", "errada12");
        controle.confirmar();

        servidor.responderLogin(Resposta.falha("Nome ou senha inválidos."));

        assertEquals(Estado.EDITANDO, controle.estado());
        assertEquals(Optional.of("Nome ou senha inválidos."), controle.mensagem());
        assertEquals("", controle.formulario().senha());
        assertEquals("Ana", controle.formulario().nome());
        assertFalse(conta.logado());
    }

    @Test
    @DisplayName("Enter é ignorado durante o envio (não manda duas vezes)")
    void enterDuranteEnvio() {
        preencher("Ana", "senha123");
        controle.confirmar();
        controle.confirmar();
        controle.caractere('x');

        assertEquals(1, servidor.chamadas.size());
        assertFalse(controle.podeVoltar(), "Esc também espera a resposta");
    }

    @Test
    @DisplayName("formulário incompleto não chama o servidor")
    void incompleto() {
        controle.confirmar();

        assertTrue(servidor.chamadas.isEmpty());
        assertEquals(Optional.of("Digite o nome."), controle.mensagem());
        assertEquals(Estado.EDITANDO, controle.estado());
    }

    @Test
    @DisplayName("criar conta já entra: cadastro seguido de login")
    void criarContaJaEntra() {
        controle.alternarModo();
        preencher("Bia_2", "senha123");
        controle.confirmar();
        assertEquals(Optional.of(ControleConta.CRIANDO), controle.mensagem());

        servidor.responderCadastro(Resposta.sucesso(new UsuarioCriado(1, "Bia_2")));
        servidor.responderLogin(Resposta.sucesso(new Sessao("Bia_2", "tok")));

        assertEquals(List.of("cadastrar Bia_2 senha123", "entrar Bia_2 senha123"), servidor.chamadas);
        assertEquals(Estado.CONCLUIDO, controle.estado());
        assertTrue(conta.logado());
    }

    @Test
    @DisplayName("nome repetido no cadastro mostra o erro e não tenta entrar")
    void cadastroRecusado() {
        controle.alternarModo();
        preencher("Ana", "senha123");
        controle.confirmar();

        servidor.responderCadastro(Resposta.falha("Esse nome já está em uso."));

        assertEquals(List.of("cadastrar Ana senha123"), servidor.chamadas);
        assertEquals(Optional.of("Esse nome já está em uso."), controle.mensagem());
        assertEquals(Modo.CRIAR_CONTA, controle.formulario().modo());
        assertFalse(conta.logado());
    }

    @Test
    @DisplayName("conta criada mas o login falhou: avisa e volta ao modo Entrar com o nome preenchido")
    void contaCriadaSemEntrar() {
        controle.alternarModo();
        preencher("Ana", "senha123");
        controle.confirmar();

        servidor.responderCadastro(Resposta.sucesso(new UsuarioCriado(1, "Ana")));
        servidor.responderLogin(Resposta.falha("Não foi possível conectar ao servidor."));

        assertEquals(Optional.of(ControleConta.CONTA_CRIADA_SEM_ENTRAR + "Não foi possível conectar ao servidor."),
                controle.mensagem());
        assertEquals(Modo.ENTRAR, controle.formulario().modo());
        assertEquals("Ana", controle.formulario().nome());
        assertFalse(conta.logado());
    }

    @Test
    @DisplayName("servidor desligado: mostra a mensagem e continua convidado")
    void servidorDesligado() {
        preencher("Ana", "senha123");
        controle.confirmar();

        servidor.responderLogin(Resposta.falha("Não foi possível conectar ao servidor."));

        assertEquals(Optional.of("Não foi possível conectar ao servidor."), controle.mensagem());
        assertTrue(controle.podeVoltar());
        assertFalse(conta.logado());
    }
}
