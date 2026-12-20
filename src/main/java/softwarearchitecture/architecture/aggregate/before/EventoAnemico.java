package softwarearchitecture.architecture.aggregate.before;

/** Modelo anêmico: só dados com getters e setters. Qualquer um pode deixar o evento num estado inválido. */
public class EventoAnemico {
    private final String id;
    private int capacidade;
    private int vendidos;

    public EventoAnemico(String id, int capacidade, int vendidos) {
        this.id = id;
        this.capacidade = capacidade;
        this.vendidos = vendidos;
    }

    public String getId() { return id; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public int getVendidos() { return vendidos; }
    public void setVendidos(int vendidos) { this.vendidos = vendidos; }

    public EventoAnemico copia() {
        return new EventoAnemico(id, capacidade, vendidos);
    }
}
