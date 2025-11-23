public class Wallet {
    private static int nextToken = 1000;
    private int token;
    private String owner;
    private int isepCoins;

    public Wallet(String owner) {
        this.owner = owner;
        this.token = nextToken++;
        this.isepCoins = 0;
    }

    // Méthodes de gestion des fonds
    public void setIsepCoins(int isepCoins) {
        this.isepCoins = isepCoins;
    }

    public void addCoins(int amount) {
        this.isepCoins += amount;
    }

    // Retire les fonds si le solde est suffisant (logique de transaction)
    public boolean removeCoins(int amount) {
        if (this.isepCoins >= amount) {
            this.isepCoins -= amount;
            return true;
        }
        return false;
    }

    // Getters
    public int getToken() { return token; }
    public String getOwner() { return owner; }
    public int getIsepCoins() { return isepCoins; }

    @Override
    public String toString() {
        return "Wallet [owner=" + owner + ", token=" + token + ", coins=" + isepCoins + "]";
    }
}