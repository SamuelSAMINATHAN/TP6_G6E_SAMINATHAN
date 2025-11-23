import java.util.*;

public class Main {
    // Question 2.1 & 2.2: Dictionnaire (Map) pour les portefeuilles (accès rapide O(1))
    public static Map<Integer, Wallet> wallets = new HashMap<>();
    // Question 3.1 & 3.2: Liste (List) pour la blockchain (ordre séquentiel)
    public static List<Block> blockchain = new ArrayList<>();

    public static void main(String[] args) {
        String[] eleves = {"Alice", "Bob", "Charlie", "David", "Eve"}; // Alice est l'hacker

        // Initialisation des portefeuilles
        for (String nom : eleves) {
            Wallet w = new Wallet(nom);
            w.setIsepCoins(10);
            wallets.put(w.getToken(), w);
        }

        System.out.println("--- Initialisation terminée ---");
        wallets.values().forEach(System.out::println);

        lancerSimulation();
        analyserBlockchain();
    }

    public static void lancerSimulation() {
        System.out.println("\n--- Début de la Simulation ---");

        Block currentBlock = new Block();
        List<Wallet> walletList = new ArrayList<>(wallets.values());
        Random rand = new Random();

        // 55 Transactions aléatoires
        for (int i = 0; i < 55; i++) {
            Wallet source;
            Wallet dest;
            do {
                source = walletList.get(rand.nextInt(walletList.size()));
                dest = walletList.get(rand.nextInt(walletList.size()));
            } while (source.equals(dest));

            int amount = rand.nextInt(5) + 1;

            Transaction t = new Transaction(source, dest, amount);
            currentBlock = currentBlock.add(t);
        }

        // Ajout du dernier bloc non complet
        if (!currentBlock.getTransactions().isEmpty()) {
            currentBlock.pay();
            Main.blockchain.add(currentBlock);
        }
        System.out.println("\n--- Simulation terminée. " + Main.blockchain.size() + " blocs minés ---");
    }

    public static void analyserBlockchain() {
        System.out.println("\n--- Analyse de la Blockchain ---");

        // 1. Visualisation Antéchronologique
        int N = Main.blockchain.size();
        System.out.println("Affichage des blocs (du plus récent au plus ancien) :");
        for (int i = N - 1; i >= 0; i--) {
            System.out.println("Bloc n°" + (i + 1) + " (Contient " + Main.blockchain.get(i).getTransactions().size() + " transactions) :");
            System.out.println(Main.blockchain.get(i));
        }

        // 2. Rapport d'activité
        Map<String, Integer> activityMap = new HashMap<>();
        Map<String, Integer> volumeMap = new HashMap<>();
        String hacker = "Alice";

        for (Block b : Main.blockchain) {
            for (Transaction t : b.getTransactions()) {
                if (t.isPayed()) {
                    String sender = t.getOrigin().getOwner();
                    activityMap.put(sender, activityMap.getOrDefault(sender, 0) + 1);
                    volumeMap.put(sender, volumeMap.getOrDefault(sender, 0) + t.getIsepCoins());
                }
            }
        }

        System.out.println("\n--- Rapport d'activité ---");
        for (String user : activityMap.keySet()) {
            String alert = user.equals(hacker) ? " (HACKER DETECTÉ!)" : "";
            System.out.println(user + " : " + activityMap.get(user) + " transactions validées (" + volumeMap.get(user) + " Coins envoyés)." + alert);
        }

        // 3. Bonus : Graphe et Matrice d'adjacence
        System.out.println("\n--- Graphe des interactions (Matrice d'adjacence) ---");
        List<String> names = new ArrayList<>();
        wallets.values().forEach(w -> names.add(w.getOwner()));

        int size = names.size();
        int[][] adjMatrix = new int[size][size];

        // Calcul de la matrice: M[i][j] = volume de Coins transférés de i à j
        for (Block b : Main.blockchain) {
            for (Transaction t : b.getTransactions()) {
                if (t.isPayed()) {
                    int srcIdx = names.indexOf(t.getOrigin().getOwner());
                    int dstIdx = names.indexOf(t.getDestination().getOwner());
                    adjMatrix[srcIdx][dstIdx] += t.getIsepCoins(); // Poids = Volume de Coins
                }
            }
        }

        // Affichage de la matrice
        System.out.print("      ");
        for(String n : names) System.out.print(String.format("%-8s", n));
        System.out.println();

        for (int i = 0; i < size; i++) {
            System.out.print(String.format("%-8s", names.get(i)));
            for (int j = 0; j < size; j++) {
                System.out.print(String.format("%-8d", adjMatrix[i][j]));
            }
            System.out.println();
        }

        // Génération du code DOT pour la visualisation du graphe
        String dotCode = generateDotGraph(names, adjMatrix);
        System.out.println("\n--- Code DOT pour visualisation Graphviz (Bonus) ---");
        System.out.println("Copiez le code ci-dessous dans un outil en ligne (ex: WebGraphviz) pour visualiser le graphe.");
        System.out.println(dotCode);
    }

    /**
     * Génère la description du graphe en format DOT à partir de la matrice d'adjacence.
     * @param names Liste ordonnée des noms des propriétaires de portefeuilles.
     * @param adjMatrix Matrice d'adjacence (poids = volume de coins transférés).
     * @return Le code du graphe au format DOT.
     */
    public static String generateDotGraph(List<String> names, int[][] adjMatrix) {
        StringBuilder dot = new StringBuilder();
        dot.append("digraph BlockchainInteractions {\n");
        dot.append("    rankdir=LR; // Orientation de gauche à droite\n");
        dot.append("    node [shape=circle, style=filled, fontname=\"Arial\"];\n");

        // Définir les nœuds (avec l'hacker en rouge)
        String hacker = "Alice";
        for (String name : names) {
            // Mise en évidence de l'hacker en rouge
            String color = name.equals(hacker) ? "fillcolor=\"#FF8888\", color=red" : "fillcolor=\"#CCCCFF\", color=blue";
            dot.append("    \"").append(name).append("\" [").append(color).append("];\n");
        }

        // Définir les arêtes (transactions)
        for (int i = 0; i < names.size(); i++) {
            for (int j = 0; j < names.size(); j++) {
                int weight = adjMatrix[i][j];
                if (weight > 0) {
                    String source = names.get(i);
                    String dest = names.get(j);

                    // Largeur de l'arête proportionnelle au volume de transaction (max 5.0)
                    double penwidth = Math.min(weight / 5.0, 5.0);

                    dot.append("    \"").append(source).append("\" -> \"").append(dest)
                            .append("\" [label=\"").append(weight).append(" coins\", penwidth=").append(String.format(Locale.US, "%.1f", penwidth)).append("];\n");
                }
            }
        }

        dot.append("}\n");
        return dot.toString();
    }
}