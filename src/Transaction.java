public class Transaction {
    private Wallet origin;
    private Wallet destination;
    private int isepCoins;
    private boolean payed;

    public Transaction(Wallet origin, Wallet destination, int isepCoins) {
        this.origin = origin;
        this.destination = destination;
        this.isepCoins = isepCoins;
        this.payed = false; // Par défaut, non payée
    }

    // Tente d'exécuter la transaction
    public boolean execute() {
        if (origin.removeCoins(isepCoins)) {
            destination.addCoins(isepCoins);
            this.payed = true;
            return true;
        }
        this.payed = false;
        return false;
    }

    // Getters
    public Wallet getOrigin() { return origin; }
    public Wallet getDestination() { return destination; }
    public int getIsepCoins() { return isepCoins; }
    public boolean isPayed() { return payed; }

    @Override
    public String toString() {
        String status = payed ? "VALIDÉE" : "ÉCHOUÉE (Solde insuffisant)";
        return String.format("[%s -> %s | %d Coins] Statut: %s",
                origin.getOwner(), destination.getOwner(), isepCoins, status);
    }
}