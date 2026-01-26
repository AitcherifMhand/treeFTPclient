# Treeftp

Client FTP en Java
Ait Cherif M'hand
25/01/2026

## Présentation:
TreeFTP est un client FTP en Java conçu pour émuler la commande tree de Linux, avec des paramètres inspirés des commandes normalisées définies dans la RFC 959 pour l’envoi de données vers un serveur FTP.
TreeFTP permet d'explorer l'arborescence des fichiers d'un serveur FTP pour l'afficher en mode texte (similaire à la commande tree), soit en format JSON .
## Instructions de build et d'exécution 
```bash
// pour compiler et génerer le jar
mvn clean package
// pour exécuter
java -jar target/TreeFtp.jar ftp.ubuntu.com
// Options
java -jar target/TreeFtp.jar 127.0.0.1 username password -port 2453 -json -bfs -depth 5 
```
### Conception
- Le Design Pattern Command :
Pour interagir avec le serveur FTP (envoyer un mot de passe, lister les fichiers, changer de dossier),On utilise le Pattern Command :
 Chaque instruction FTP (USER, PASS, LIST, PWD...) est encapsulée dans sa propre classe (ex: ListCommand.java, PwdCommand.java).
Cela rend le code facile à maintenir et à étendre si l'on souhaite ajouter de nouvelles fonctionnalités FTP plus tard.

- Algorithmes de Parcours (DFS et BFS):
 Le client propose deux méthodes pour scanner le serveur :
    
    1. DFS (Depth-First Search) : Explore chaque dossier en profondeur avant de passer au suivant. C'est le mode par défaut pour l'affichage textuel.

    2. BFS (Breadth-First Search) : Explore le serveur niveau par niveau. C'est particulièrement utile pour avoir une vue d'ensemble rapide des dossiers racines. 

- Le réseau n'est jamais fiable à 100% c'est pour cela il existe un système de tentatives automatiques (retries) en cas de perte de connexion.
##### E.g:
```java
public void connect() throws ConnectionException {
  int attempts = 0;
  
  while (attempts < MAX_RETRIES) {
    try {
      attempts++;
      // Tentative de connexion 
      controlSocket = new Socket(host, port);
      controlSocket.setSoTimeout(30000); // timeout 30s
      
      // Lecture de la réponse du serveur
      String response = readResponse();
      if (response.startsWith("2")) {
        return; // Connexion réussie
      }
    } catch (IOException e) {
      // En cas d'échec, attendre avant de réessayer
      if (attempts < MAX_RETRIES) {
        Thread.sleep(RETRY_DELAY_MS);
      }
    }
  }
  throw new ConnectionException("Failed after " + MAX_RETRIES + " attempts");
}
```
## Construction du JSON
La génération du JSON repose sur la classe TreeNode qui représente chaque fichier et dossier. Chaque nœud contient son nom, son type (fichier ou répertoire) et la liste de ses enfants. La méthode buildTreeNode() parcourt récursivement le serveur FTP et construit cette structure en mémoire. Une fois l'arbre complet, la classe JSONTreeBuilder utilise la bibliothèque Gson pour sérialiser l'objet Java en JSON.
```java
public static String toJSON(TreeNode root, boolean pretty) {
  Gson gson;
  if (pretty) {
    // Formatage avec indentation pour lisibilité
    gson = new GsonBuilder().setPrettyPrinting().create();
  } else {
    gson = new Gson();
  }
  // Sérialisation automatique de l'arbre complet
  return gson.toJson(root);
}
```
## Parcours en Largeur (BFS)
Le parcours breadth-first utilise une file (Queue) pour explorer le serveur niveau par niveau. On démarre avec le répertoire racine dans la queue, puis pour chaque élément qu'on retire de la file, on liste son contenu et on ajoute tous ses sous-répertoires à la fin de la queue. Pour l'affichage textuel, la fonction treeBFS utilise une LinkedHashMap qui associe chaque niveau de profondeur à une liste de chaînes à afficher, ce qui permet de maintenir l'ordre d'exploration et d'afficher tous les éléments d'un même niveau ensemble.
```java
private void treeBFS(String path, int maxDepth) throws IOException {
  Queue queue = new LinkedList<>();
  queue.add(new PathDepthPair(path, 0, null));
  
  // Map pour stocker les enfants de chaque répertoire
        Map<String, List<TreePrintNode>> childrenByParent = new LinkedHashMap<>();
  
  while (!queue.isEmpty()) {
    PathDepthPair current = queue.poll();
    
    // Exploration du répertoire courant
    ListCommand listCmd = new ListCommand(client);
    if (listCmd.execute()) {
      for (String line : listCmd.getListing()) {
        // Extraction du nom et du type
        boolean isDirectory = line.startsWith("d");
        if (isDirectory) {
          queue.add(new PathDepthPair(childPath, depth + 1, currentPath));
        }
      }
    }
  }
  // Affichage récursif de l'arbre construit
  printTree(childrenByParent, "", 0);
}
```
## Tolérance aux pannes :
La tolérance aux pannes face aux déconnexions réseau est gérée sur trois phases. D'abord, lors de la connexion initiale, si le serveur ne répond pas, le client effectue jusqu'à 3 tentatives avec un délai de 2 secondes entre chacune. Ensuite, pendant le login, si la connexion est perdue après l'envoi du nom d'utilisateur mais avant le mot de passe, le client détecte l'erreur, se reconnecte automatiquement et réessaye la séquence complète USER/PASS. Enfin, pendant le parcours de l'arborescence, si une IOException contenant "Connection" est levée, elle est capturée et remontée avec un message explicite indiquant le dossier qui posait problème. Il existe aussi un timeout de 30 secondes sur le socket pour éviter de bloquer indéfiniment en cas de serveur qui ne répond plus.
## UML :
![uml](uml.png)
## Structure:
```
.
├── dependency-reduced-pom.xml
├── doc
│   ├── README.md
│   └── uml.png
├── pom.xml
└── src
    ├── main
    │   └── java
    │       └── sr1
    │           ├── Client.java
    │           ├── commands
    │           │   ├── CdupCommand.java
    │           │   ├── Commands.java
    │           │   ├── CwdCommand.java
    │           │   ├── ListCommand.java
    │           │   ├── PassCommand.java
    │           │   ├── PasvCommand.java
    │           │   ├── PwdCommand.java
    │           │   ├── QuitCommand.java
    │           │   └── UserCommand.java
    │           ├── exception
    │           │   └── ConnectionException.java
    │           ├── Main.java
    │           └── tree
    │               ├── JSONTreeBuilder.java
    │               ├── NodeType.java
    │               ├── Tree.java
    │               └── TreeNode.java
    └── test
        └── java
            └── sr1
                ├── ClientTest.java
                ├── commands
                │   ├── CdupCommandTest.java
                │   ├── CommandsTest.java
                │   ├── CwdCommandTest.java
                │   ├── ListCommandTest.java
                │   ├── PassCommandTest.java
                │   ├── PasvCommandTest.java
                │   ├── PwdCommandTest.java
                │   ├── QuitCommandTest.java
                │   └── UserCommandTest.java
                └── tree
                    ├── JSONTreeBuilderTest.java
                    ├── TreeNodeTest.java
                    └── TreeTest.java
```
