# Treeftp


## Présentation:
TreeFTP est un client FTP en Java conçu pour émuler la commande tree de Linux, avec des paramètres inspirés des commandes normalisées définies dans la RFC 959 pour l’envoi de données vers un serveur FTP.
TreeFTP permet d'explorer l'arborescence des fichiers d'un serveur FTP pour m'afficher en mode texte (similaire à la commande tree), soit en format JSON .
### Conception
- Le Design Pattern Command :
Pour interagir avec le serveur FTP (envoyer un mot de passe, lister les fichiers, changer de dossier), je n'ai pas écrit de grosses fonctions complexes. À la place, j'utilise le Pattern Command :
 Chaque instruction FTP (USER, PASS, LIST, PWD...) est encapsulée dans sa propre classe (ex: ListCommand.java, PwdCommand.java).
Cela rend le code facile à maintenir et à étendre si l'on souhaite ajouter de nouvelles fonctionnalités FTP plus tard.

- Algorithmes de Parcours (DFS et BFS):
 Le client propose deux méthodes pour scanner le serveur :
    
    1. DFS (Depth-First Search) : Explore chaque dossier en profondeur avant de passer au suivant. C'est le mode par défaut pour l'affichage textuel.

    2. BFS (Breadth-First Search) : Explore le serveur niveau par niveau. C'est particulièrement utile pour avoir une vue d'ensemble rapide des dossiers racines. 

- Le réseau n'est jamais fiable à 100% c'est pour cela j'ai ajouté Un système de tentatives automatiques (retries) en cas de perte de connexion.

## Construction du JSON
La génération du JSON repose sur la classe TreeNode qui représente chaque fichier et dossier. Chaque nœud contient son nom, son type (fichier ou répertoire) et la liste de ses enfants. La méthode buildTreeNode() parcourt récursivement le serveur FTP et construit cette structure en mémoire. Une fois l'arbre complet, la classe JSONTreeBuilder utilise la bibliothèque Gson pour sérialiser l'objet Java en JSON.

## Parcours en Largeur (BFS)
Le parcours breadth-first utilise une file (Queue) pour explorer le serveur niveau par niveau. On démarre avec le répertoire racine dans la queue, puis pour chaque élément qu'on retire de la file, on liste son contenu et on ajoute tous ses sous-répertoires à la fin de la queue. Pour l'affichage textuel, j'utilise une LinkedHashMap qui associe chaque niveau de profondeur à une liste de chaînes à afficher, ce qui permet de maintenir l'ordre d'exploration et d'afficher tous les éléments d'un même niveau ensemble.

## Tolérance aux pannes :
La tolérance aux pannes face aux déconnexions réseau est gérée sur trois phases. D'abord, lors de la connexion initiale, si le serveur ne répond pas, le client effectue jusqu'à 3 tentatives avec un délai de 2 secondes entre chacune. Ensuite, pendant le login, si la connexion est perdue après l'envoi du nom d'utilisateur mais avant le mot de passe, le client détecte l'erreur, se reconnecte automatiquement et réessaye la séquence complète USER/PASS. Enfin, pendant le parcours de l'arborescence, si une IOException contenant "Connection" est levée, elle est capturée et remontée avec un message explicite indiquant le dossier qui posait problème. J'ai aussi ajouté un timeout de 30 secondes sur le socket pour éviter de bloquer indéfiniment en cas de serveur qui ne répond plus.
## UML :
![uml](uml.png)
## Structure:
```
.
├── README.md
└── treeftp
    ├── pom.xml
    ├── src
    │   ├── main
    │   │   └── java
    │   │       └── sr1
    │   │           ├── Client.java
    │   │           ├── commands
    │   │           │   ├── CdupCommand.java
    │   │           │   ├── Commands.java
    │   │           │   ├── CwdCommand.java
    │   │           │   ├── ListCommand.java
    │   │           │   ├── PassCommand.java
    │   │           │   ├── PasvCommand.java
    │   │           │   ├── PwdCommand.java
    │   │           │   ├── QuitCommand.java
    │   │           │   └── UserCommand.java
    │   │           ├── ConnectionException.java
    │   │           ├── JSONTreeBuilder.java
    │   │           ├── Main.java
    │   │           └── TreeNode.java
    │   └── test
    │       └── java
    │           └── sr1
    │               ├── ClientTest.java
    │               ├── commands
    │               │   ├── CommandsTest.java
    │               │   ├── ListCommandTest.java
    │               │   ├── PwdCommandTest.java
    │               │   └── UserCommandTest.java
    │               ├── JSONTreeBuilderTest.java
    │               └── TreeNodeTest.java

```
## Trace d'execution:

```bash
``
mvn clean package
java -jar target/TreeFtp.jar ftp.ubuntu.com
// Options
java -jar target/TreeFtp.jar 127.0.0.1 username password -port 2453 -json -bfs -depth 5 
``
````
-------------------------------

```bash
m-hand.ait-cherif.etu@a10p23:~/Desktop/sr1-tp1-ait-cherif/treeftp$ mvn clean package 
[INFO] Scanning for projects...
[INFO] 
[INFO] ----------------------------< sr1:treeftp >-----------------------------
[INFO] Building treeftp 1.0-SNAPSHOT
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- maven-clean-plugin:3.4.0:clean (default-clean) @ treeftp ---
[INFO] 
[INFO] --- maven-resources-plugin:3.3.1:resources (default-resources) @ treeftp ---
[INFO] skip non existing resourceDirectory /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/src/main/resources
[INFO] 
[INFO] --- maven-compiler-plugin:3.13.0:compile (default-compile) @ treeftp ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling 14 source files with javac [debug release 11] to target/classes
[INFO] 
[INFO] --- maven-resources-plugin:3.3.1:testResources (default-testResources) @ treeftp ---
[INFO] skip non existing resourceDirectory /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/src/test/resources
[INFO] 
[INFO] --- maven-compiler-plugin:3.13.0:testCompile (default-testCompile) @ treeftp ---
[INFO] Recompiling the module because of changed dependency.
[INFO] Compiling 12 source files with javac [debug release 11] to target/test-classes
[INFO] 
[INFO] --- maven-surefire-plugin:3.3.0:test (default-test) @ treeftp ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running sr1.ClientTest
Connection attempt 1 of 3...
Connection attempt 1 failed: invalid.host.nowhere
Retrying in 2 seconds...
Connection attempt 2 of 3...
Connection attempt 2 failed: invalid.host.nowhere
Retrying in 2 seconds...
Connection attempt 3 of 3...
Connection attempt 3 failed: invalid.host.nowhere
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.766 s -- in sr1.ClientTest
[INFO] Running sr1.JSONTreeBuilderTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in sr1.JSONTreeBuilderTest
[INFO] Running sr1.TreeNodeTest
[INFO] Tests run: 19, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in sr1.TreeNodeTest
[INFO] Running commands.QuitCommandTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.041 s -- in commands.QuitCommandTest
[INFO] Running commands.CdupCommandTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in commands.CdupCommandTest
[INFO] Running commands.CwdCommandTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in commands.CwdCommandTest
[INFO] Running commands.CommandsTest
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in commands.CommandsTest
[INFO] Running commands.PassCommandTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in commands.PassCommandTest
[INFO] Running commands.PwdCommandTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in commands.PwdCommandTest
[INFO] Running commands.ListCommandTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in commands.ListCommandTest
[INFO] Running commands.PasvCommandTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in commands.PasvCommandTest
[INFO] Running commands.UserCommandTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in commands.UserCommandTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 144, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] 
[INFO] --- maven-jar-plugin:3.4.2:jar (default-jar) @ treeftp ---
[INFO] Building jar: /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/target/treeftp-1.0-SNAPSHOT.jar
[INFO] 
[INFO] --- maven-shade-plugin:3.5.1:shade (default) @ treeftp ---
[INFO] Including com.google.code.gson:gson:jar:2.10.1 in the shaded jar.
[INFO] Dependency-reduced POM written at: /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/dependency-reduced-pom.xml
[WARNING] gson-2.10.1.jar, treeftp-1.0-SNAPSHOT.jar define 1 overlapping resource: 
[WARNING]   - META-INF/MANIFEST.MF
[WARNING] maven-shade-plugin has detected that some files are
[WARNING] present in two or more JARs. When this happens, only one
[WARNING] single version of the file is copied to the uber jar.
[WARNING] Usually this is not harmful and you can skip these warnings,
[WARNING] otherwise try to manually exclude artifacts based on
[WARNING] mvn dependency:tree -Ddetail=true and the above output.
[WARNING] See https://maven.apache.org/plugins/maven-shade-plugin/
[INFO] Replacing /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/target/TreeFtp.jar with /home/m1io/m-hand.ait-cherif.etu/Desktop/sr1-tp1-ait-cherif/treeftp/target/treeftp-1.0-SNAPSHOT-shaded.jar
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  7.001 s
[INFO] Finished at: 2026-01-19T15:03:08+01:00
[INFO] --------------------------------------------------
m-hand.ait-cherif.etu@a10p23:~/Desktop/sr1-tp1-ait-cherif/treeftp$ java -jar target/TreeFtp.jar 127.0.0.1 -port 2453
Connecting to 127.0.0.1...
Connection attempt 1 of 3...
Connected successfully!

Logging in as anonymous...

Connection successful!
Traversal mode: Depth-First

├── MONITORAT_Déclaration octobre 2025 Ait Cherif.pdf
├── MONITORAT_Déclaration%20octobre%202025.xlsx_0.ods
├── testserver.py

Connection closed!

```