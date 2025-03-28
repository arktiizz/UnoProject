package server.network;

import server.server.Server;
import server.server.ServerException;

import java.io.IOException;
import java.net.Socket;
import java.util.Objects;
import java.util.regex.Pattern;

public class UserConnexion {
    private ThreadConnexion threadConnexion = null;
    // Voir à la fin de la classe pour la manière de gérer le protocole


    private String pseudo;
    private Server serveur;
    private Socket socket;
    private boolean valide = false;

    /**
     * A ce stade, on a pas encore échangé avec l'utilisateur. Donc on a
     * pas encore son pseudo
     */
    public UserConnexion(Socket socket, Server serveur) {
        // On ne fait pas de contrôle. C'est le serveur qui appelle ce constructeur et on fait l'hypothèse
        // qu'il n'est pas buggé...
        this.socket = socket;
        this.serveur = serveur;

        threadConnexion = new ThreadConnexion(this, socket);
        threadConnexion.start();
    }

    // ************* quelques méthodes standard d'une classe Java **********************

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public boolean estValide() {
        return valide;
    }

    public void setEstValide(boolean valide) {
        this.valide = valide;
    }

    public Server getServeur() {
        return serveur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserConnexion that = (UserConnexion) o;
        return Objects.equals(pseudo, that.pseudo);
    }

    @Override
    public String toString() {
        return "ConnexionUtilisateur{" +
                "pseudo='" + pseudo + '\'' +
                '}';
    }

    // ********* gestion du protocole ***********

    // ********* Le protocole *************

    // Les messages reçus cotés serveur
    private final static String regexCONNEXION = "^@CONNEXION \\p{Alnum}+$";
    private final static String regexDECONNEXION = "^@DECONNEXION+$";
    private final static String regexMP_TO = "^@MP_TO \\p{Alnum}+ .*$"; // \p{Alnum}+ représente le pseudo, et .* c'est le contenu du message
    private final static String regexTO_ALL = "^@TO_ALL .*$";

    // Les messages envoyés par le serveur. Le client recevra ce type de message, mais le serveur lui ne peut pas les recevoir (il les ignorera)
    // Ces messages ne sont pas vérifiés coté serveur. Libre au client de les vérifier ou pas. Ici, on pourrait même les supprimer du code
    private final static String regexMP_FROM = "^@MP_FROM \\p{Alnum}+ .*$";
    private final static String regexPUBLIC_FROM = "^@PUBLIC_FROM \\p{Alnum}+ .*$";
    private final static String regexERROR = "^@ERROR .*$";

    private final static String[] protocole = {regexCONNEXION, regexDECONNEXION, regexMP_TO, regexTO_ALL}; // Liste des messages possiblement réçus

    public void traiterMessage(String message) {
        if (message == null) {
            valide = false;
            try
            {
                serveur.remove(this);
            }
            catch (ServerException e)
            {
                // De toute façon, c'est mort et on ignore
            }

            return;
        }

        if (! verifieProtocole(message)) {
            threadConnexion.envoyerMessage("@ERROR ce que vous dites n'a aucun sens. Votre message est ignoré");
            return;
        }

        // On récupère le premier mot pour savoir comment traiter le message
        String typeMessage = message.split(" ")[0];
        switch (typeMessage) {

            // ici, il faut déterminer le type du message. En fonction de ce type, il faudra appeler
            // la fonction appropriée. C'est à vous de l'écrire. Ce sera dans ces méthodes que
            // vous construirez le bon message avec les balises MP_FROM ou PUBLIC_FROM
            case "@CONNEXION" -> traiterConnexion(message);
            case "@DECONNEXION" -> traiterDeconnexion();
            case "@MP_TO" -> traiterMP_TO(message);
            case "@TO_ALL" -> traiterTO_ALL(message);

             default -> System.err.println("Ce type de message nexiste pas : "+typeMessage);
        }
    }

    private void traiterTO_ALL(String message)
    {
        if (getPseudo() != null)
            getServeur().messagePublic(this, message);
        else
            threadConnexion.envoyerMessage("@ERROR Veuillez entrer un nom avant de commencer a communiquer");
    }

    /**
     * L'utilisateur a émis un message privé vers un destinataire (par exemple Alice). C'est le serveur
     * qui sait si Alice est connecté ou pas et que fera le nécessaire. C'est pourquoi, il faut lui donner l'émetteur (this),
     * le destinatairte (connu par son pseudo stocké dans mots[1], et enfin le message proprement dit (les mots 2 à N)
     * @param message Par exemple "@MP_TP Alice Salut Alice, tu vas bien ?"
     */
    private void traiterMP_TO(String message) {
        String[] mots = message.split(" ");
        try
        {
            getServeur().messagePrive(this, mots[1], message);
        }
        catch (ServerException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * L'émetteur signale qu'il se déconnecte. Donc le serveur doit le supprimé de sa liste, sa socket est close, et son
     * thread doit être arrêté.
     */
    private void traiterDeconnexion() {
        try {
            this.serveur.messagePublic(this, "Je suis parti"); // Pour que tout le monde le sache
            this.serveur.remove(this);
            this.socket.close();
            this.threadConnexion.fin();
        } catch (ServerException e)
        {
            throw new RuntimeException(e);
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Après avoir accepté la connexion, le serveur attend se message pour pouvoir initialiser le pseudo. Si un
     * autre utilisateur
     * @param message Par exemple "@CONNEXION Alice"
     */
    private void traiterConnexion(String message) {
        String[] mots = message.split(" ");

        try
        {
            getServeur().get(mots[1]);
            threadConnexion.envoyerMessage("@ERROR nom d'utilisateur deja utilisé");
        }
        catch (ServerException e)
        {
            setPseudo(mots[1]);
            System.out.println("Connexion de " + mots[1]);
        }
    }


    /**
     * L'émetteur envoie le message public "message" à tout le monde. Le serveur va itérativement envoyer, grâce
     * à envoyerMessagePublic, le message à chacun des utilisateurs connectés. Le message que l'émetteur envoie
     * est de la forme @TO_ALL message. Il faut donc enlever le premier mot (@TO_ALL) puis empaqueter le message
     * dans le format @PUBLIC_FROM pseudoMetteur message qui sera envoyé à cette utilisateur distant
     * @param emetteur L'emetteur du message public
     * @param message Le message complet @TO_ALL message à empaqueter dans PUBLIC_FROM
     */
    public void envoyerMessagePublic(UserConnexion emetteur, String message)
    {
        message = message.replace("@TO_ALL", "@PUBLIC_FROM " + emetteur.pseudo);
        threadConnexion.envoyerMessage(message);
    }

    /**
     * C'est presque la même chose que envoyerMessagePublic, sauf que là, c'est juste destiné à cet utilisateur
     * distant.
     * @param emetteur
     * @param message
     */
    public void envoyerMessagePrive(UserConnexion emetteur, String message)
    {
        String mots[] = message.split(" ");
        mots[0] = "";
        mots[1] = "";
        message = "@MP_FROM " + emetteur.getPseudo() + getContenu(mots);
        threadConnexion.envoyerMessage(message);
    }

    /**
     * Le contenu d'un message est sûrement composé de plusieurs mots séparés par des espaces. On regroupe tous ces mots
     * dans une seule et même chaine de caractères
     * @param mots le tableau contenant tous les mots du message. On reconstruit une seule et même String
     * @return la chaine de caractères construite
     */
    private String getContenu(String[] mots) {
        String contenu = "";
        for (int i=0; i<mots.length-1; i++) {
            contenu += mots[i]+" ";
        }
        contenu += mots[mots.length-1];
        return contenu;
    }

    /**
     * Le tableau de String 'protocole' définit précédemment contient tous les message susceptible d'être reçu d'un
     * utilisateur distant. On vérifie que le message correspond bienà l'un d'entre eux
     * @param message Le message dont on veut vérifier la conformité
     * @return true si ce message est conforme, false sinon
     */
    public boolean verifieProtocole(String message) {
        for (String phraseDuProtocole : protocole) {
            if (verifiePhraseDuProtocole(message, phraseDuProtocole))
                return true;
        }
        return false;
    }

    /**
     * Chaque phrase du protocol est définie par une expression régulière. Attention, si le principe est évidemment
     * le même qu'en shell, la syntaxe Java est parfois un peut différente... En plus, ici, on autorise les mots
     * clés en minuscule (@TO_ALL ou @TO_all ou @to_all, etc.)
     * @param message Le message à vérifier
     * @param phrase La phrase du protocole  à laquelle on compare le message
     * @return true si ça matche, false sinon
     */
    public boolean verifiePhraseDuProtocole(String message, String phrase) {
        Pattern pattern = Pattern.compile(phrase, Pattern.CASE_INSENSITIVE);
        return pattern.matcher(message).matches();
    }
}
