package missaomarte.application.servidor;

/** Recebe o resultado de uma chamada ao servidor, com valor ou erro. */
@FunctionalInterface
public interface Callback<T> {

    void aoTerminar(Resposta<T> resposta);
}
