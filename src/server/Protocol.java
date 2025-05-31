    package server;

    public class Protocol
    {
        // ******* MESSAGES RECU PAR LE SERVEUR ********
        /*
        Message envoyé lorsque le joueur connecté donne son pseudo. Par exemple @CONNEXION Alice"
        */
        public final static String regexCONNECTION = "^@CONNECT \\p{Alnum}+$";

        public final static String regexDISCONNECTION = "^@DISCONNECT";			// évident

        public final static String regexSTART_GAME = "^@START_GAME$";			// Lorsque le joueur 1 décide de démarrer la partie

        /*
        Message envoyé par le joueur quand il pose une carte. Par exemple @CARTE_JOUEE 2 Jaune
        */
        public final static String regexPLAY_CARD = "^@PLAY_CARD \\w+ \\w+$";

        public final static String regexEND_TURN = "^@END_TURN$";					// évident

        public final static String regexDRAWCARD = "^@DRAW";						// évident

        public final static String regexUNO = "^@UNO$";							// évident

        public final static String[] entries = {
                regexCONNECTION,
                regexDISCONNECTION,
                regexSTART_GAME,
                regexPLAY_CARD,
                regexEND_TURN,
                regexDRAWCARD,
                regexUNO
        };

    // ****** MESSAGES ENVOYES PAR LE SERVEUR *******



        /*
         * Envoyer pour confirmer la connexion du joueur, le pseudonyme de celui-ci ansi que sa capacité a lancer une partie
         * Ex: @CONNECTED Alice 1 // Connecté en tant que Alice peut lance la partie
         * Ex: @CONNECTED Bob 0 // Conecté en tant que bob, et ne peut pas lancer la partie
         */
        private final static String regexCONNECTED = "^@CONNECTED \\p{Alnum}+ \\d$";

        private final static String regexGAME_START = "^@GAME_START$";

        /*
        Message que le serveur envoie chaque fois qu'une action modifie l'un main d'un joueur, n'importe lequel. Par
        exemple : @LISTE_JOUEURS (Alice;3) (Bob;7) (Chloé;1)
        Dans cet exemple, il y a 3 joueurs : Alice tient 3 cartes, Bob en tient 7 et Chloé en tient une seule
        Le message ne donne que le nombre de cartes tenues, pas leurs valeurs évidemment.
        En général, tous les joueurs recoivent le même message au même moment
        */
        private final static String regexPLAYER_LIST = "^@PLAYER_LIST (\\[\\w+;\\d+] ?)+$";

        /*
        Lorsque la main d'un joueur a été modifiée car il a posé une carte, pioché une carte ou été puni, alors le serveur lui renvoie
        sa main complète, avec la valeur de chacune des cartes. Par exemple : @MAIN (2;Jaune) (+2;Vert)
        */

        private final static String regexHAND = "^@HAND (\\[\\w+;\\w+] ?)+$";

        /*
        C'est un message simple envoyé par le serveur pour donner une info. Par exemple quand un nouveau joueur se connecte, ou se déconnecte
        */
        private final static String regexINFO = "^@INFO .*$";

        /*
        Même chose mais c'est un message d'erreur. Souvent, une punition est reçue dans le même temps.
        */
        private final static String regexERROR = "^@ERROR .*$";

        /*
         * Notify the discard pile change, with the last placed card argument "@DISCARD_PILE plus2 Red"
         */
        private final static String regexDISCARD_PILE = "^@DISCARD_PILE \\w+ \\w+$";

        public final static String regexTURN_START = "^@TURN_START \\p{Alnum}+$";
        public final static String regexTURN_END = "^@TURN_END \\p{Alnum}+$";

        private final static String regexWIN = "^@WIN$";

        // Send the winner's name
        private final static String regexEND_GAME = "^@LOOSE \\p{Alnum}+";
    }
