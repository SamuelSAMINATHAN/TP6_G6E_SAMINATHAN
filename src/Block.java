import java.util.*;

public class Block {
    // Question 1.1 et 1.2 : Utilisation de Deque (File) pour FIFO
    private Deque<Transaction> transactions;
    private static final int MAX_TRANSACTIONS = 10;

    public Block() {
        this.transactions = new ArrayDeque<>();
    }

    public Block add(Transaction t) {
        // Ajouter la transaction au bloc
        this.transactions.add(t);

        if (this.transactions.size() >= MAX_TRANSACTIONS) {
            // Le bloc est plein, on le mine (solder)
            this.pay();
            Main.blockchain.add(this); // Ajouter le bloc plein et soldé à la chaîne (Question 3.1)
            return new Block(); // Retourner un nouveau bloc vide
        }
        return this; // Retourner le bloc courant
    }

    public void pay() {
        // Exécuter toutes les transactions dans l'ordre FIFO
        for (Transaction t : transactions) {
            t.execute();
        }
    }

    // Getters
    public Deque<Transaction> getTransactions() { return transactions; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------\n");
        for (Transaction t : transactions) {
            sb.append("  ").append(t).append("\n");
        }
        sb.append("--------------------------------");
        return sb.toString();
    }
}