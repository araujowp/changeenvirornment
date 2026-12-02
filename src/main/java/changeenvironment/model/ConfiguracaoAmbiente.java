package changeenvironment.model;

public final class ConfiguracaoAmbiente {

    private final String bancoAv;
    private final String cliente;
    private final String ambiente;
    private final String bancoVs;

    public ConfiguracaoAmbiente(String bancoAv, String cliente, String ambiente, String bancoVs) {
        this.bancoAv = bancoAv;
        this.cliente = cliente;
        this.ambiente = ambiente;
        this.bancoVs = bancoVs;
    }

    public String getBancoAv() {
        return bancoAv;
    }

    public String getCliente() {
        return cliente;
    }

    public String getAmbiente() {
        return ambiente;
    }

    public String getBancoVs() {
        return bancoVs;
    }
}
