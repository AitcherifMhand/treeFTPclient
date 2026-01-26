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
//doc
mvn javadoc:javadoc
```
### Conception
- Le Design Pattern Command :
Pour interagir avec le serveur FTP (envoyer un mot de passe, lister les fichiers, changer de dossier),Le pattern Command est utilisé :
 Chaque instruction FTP (USER, PASS, LIST, PWD...) est encapsulée dans sa propre classe (ex: ListCommand.java, PwdCommand.java).
Cela rend le code facile à maintenir et à étendre si l'on souhaite ajouter de nouvelles fonctionnalités FTP plus tard.
###### e.g : Parsing de la réponse PASV
Extraction du port pour la connexion de données à partir de la réponse PASV du serveur.
```java
public boolean execute() throws IOException {
  client.sendCommand("PASV");
  String response = client.readResponse();
  
  // Format: "227 Entering Passive Mode (h1,h2,h3,h4,p1,p2)"
  String[] parts = response.split("[,()]");
  
  // Calcul du port: p1 * 256 + p2
  int p1 = Integer.parseInt(parts[parts.length - 2].trim());
  int p2 = Integer.parseInt(parts[parts.length - 1].trim());
  int passivePort = (p1 * 256) + p2;
  
  // Création du socket de données
  dataSocket = new Socket(client.getHost(), passivePort);
  return true;
}
```
- Algorithmes de Parcours (DFS et BFS):
 Le client propose deux méthodes pour scanner le serveur :
    
    1. DFS (Depth-First Search) : Explore chaque dossier en profondeur avant de passer au suivant. C'est le mode par défaut pour l'affichage textuel.

    2. BFS (Breadth-First Search) : Explore le serveur niveau par niveau. C'est particulièrement utile pour avoir une vue d'ensemble rapide des dossiers racines. 

- Le réseau n'est jamais fiable à 100% c'est pour cela il existe un système de tentatives automatiques (retries) en cas de perte de connexion.
##### E.g:
```java
int attempts = 0;
while (attempts < MAX_RETRIES) {
  try {
    attempts++;
    // Établit le socket de contrôle
    controlSocket = new Socket(host, port);
    // Timeout de 30s pour éviter un blocage infini
    controlSocket.setSoTimeout(30000);
    
    String response = readResponse();
    // Code 2xx indique une connexion réussie
    if (response.startsWith("2")) {
      return;
    }
  } catch (IOException e) {
    if (attempts < MAX_RETRIES) {
      // Attente de 2 secondes avant retry
      Thread.sleep(RETRY_DELAY_MS);
    }
  }
}
throw new ConnectionException("Failed after " + MAX_RETRIES + " attempts");
```

- Polymorphisme
Le polymorphisme est exploité à travers la classe abstraite Commands. Le client manipule des objets de type Commands sans connaître leur implémentation concrète :

```
Commands userCmd = new UserCommand(this, username);
Commands passCmd = new PassCommand(this, password);
Commands listCmd = new ListCommand(this, path);
```
## Classes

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

# Commands (package sr1.commands)

La classe abstraite **Commands** définit le contrat pour toutes les commandes FTP.  
Elle fournit une structure commune et des méthodes utilitaires partagées par toutes les commandes concrètes.


- NodeType (package sr1.tree) :

Énumération définissant les deux types de nœuds dans l'arborescence :
- **FILE** : représente un fichier  
- **DIRECTORY** : représente un répertoire  

Cette énumération est utilisée dans **TreeNode** pour typer chaque élément de l'arbre et faciliter le traitement différencié des fichiers et répertoires.

- Client (package sr1) :

Classe centrale gérant la connexion au serveur FTP et orchestrant l'exécution des commandes.  
Elle maintient le socket de contrôle, gère les reconnexions automatiques et coordonne les opérations de parcours d'arborescence.

- Tree (package sr1.tree) :

Classe responsable de la construction et de l'affichage de l'arborescence.  
Elle implémente deux algorithmes de parcours (**DFS** et **BFS**) et gère l'affichage textuel avec formatage en arbre.

- TreeNode (package sr1.tree) :

Structure de données représentant un nœud de l'arborescence.  
Chaque **TreeNode** contient :
- un nom  
- un type (**FILE** ou **DIRECTORY**)  
- un chemin  
- une liste d'enfants  

Cette structure récursive permet de modéliser l'arbre complet en mémoire.

- JSONTreeBuilder (package sr1.tree) :

Classe utilitaire utilisant la bibliothèque **Gson** pour sérialiser l'arborescence **TreeNode** au format **JSON**.

- ConnectionException (package sr1.exception) :

Exception levée lors des problèmes de connexion au serveur FTP.  
Elle hérite de **Exception** et encapsule les erreurs réseau pour une gestion spécifique dans le code client.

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
Le parcours breadth-first utilise une file (Queue) pour explorer le serveur niveau par niveau. On démarre avec le répertoire racine dans la queue, puis pour chaque élément retiré de la file,Le système liste le contenu et  ajoute tous ses sous-répertoires à la fin de la queue. Pour l'affichage textuel, la fonction treeBFS utilise une LinkedHashMap qui associe chaque niveau de profondeur à une liste de chaînes à afficher, ce qui permet de maintenir l'ordre d'exploration et d'afficher tous les éléments d'un même niveau ensemble.
```java
Queue<PathDepthPair> queue = new LinkedList<>();
queue.add(new PathDepthPair(path, 0, null));
// Map associant chaque chemin à ses enfants
Map<String, List<TreePrintNode>> childrenByParent = new LinkedHashMap<>();
while (!queue.isEmpty()) {
  PathDepthPair current = queue.poll();
  // Arrêt si profondeur maximale atteinte
  if (maxDepth >= 0 && current.depth >= maxDepth) {
    continue;
  }
  // Liste le contenu du répertoire courant
  ListCommand listCmd = new ListCommand(client);
  if (listCmd.execute()) {
    for (String line : listCmd.getListing()) {
      // Les répertoires sont ajoutés à la queue
      if (isDirectory) {
        queue.add(new PathDepthPair(childPath, depth + 1, currentPath));
      }
    }
  }
}
```
## Tolérance aux pannes :
La tolérance aux pannes face aux déconnexions réseau est gérée sur trois phases. D'abord, lors de la connexion initiale, si le serveur ne répond pas, le client effectue jusqu'à 3 tentatives avec un délai de 2 secondes entre chacune. Ensuite, pendant le login, si la connexion est perdue après l'envoi du nom d'utilisateur mais avant le mot de passe, le client détecte l'erreur, se reconnecte automatiquement et réessaye la séquence complète USER/PASS. Enfin, pendant le parcours de l'arborescence, si une IOException contenant "Connection" est levée, elle est capturée et remontée avec un message explicite indiquant le dossier qui posait problème. Il existe aussi un timeout de 30 secondes sur le socket pour éviter de bloquer indéfiniment en cas de serveur qui ne répond plus.

## UML :
![uml](uml.png)