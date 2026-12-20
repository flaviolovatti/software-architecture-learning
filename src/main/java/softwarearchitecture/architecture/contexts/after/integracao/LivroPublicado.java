package softwarearchitecture.architecture.contexts.after.integracao;

/**
 * Linguagem publicada: o único contrato que os contextos compartilham. Pequeno, estável e nomeado em passado.
 * Cada contexto pega daqui o que interessa e traduz para o seu próprio modelo.
 */
public record LivroPublicado(String isbn, String titulo, int pesoGramas) {
}
