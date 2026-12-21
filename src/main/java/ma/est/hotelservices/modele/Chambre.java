package ma.est.hotelservices.modele;

/** Une chambre identifiée par son numéro et sa capacité. */
public class Chambre {
    private final String numero;
    private final int capacite;

    /**
     * Crée une chambre.
     *
     * @param numero le numéro de la chambre
     * @param capacite le nombre maximal de personnes
     */
    public Chambre(String numero, int capacite) {
        this.numero = numero;
        this.capacite = capacite;
    }

    /**
     * Retourne le numéro de la chambre.
     *
     * @return le numéro
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Retourne la capacité de la chambre.
     *
     * @return le nombre maximal de personnes
     */
    public int getCapacite() {
        return capacite;
    }
}
