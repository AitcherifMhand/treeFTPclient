# Treeftp


## Présentation:
TreeFTP est un client FTP en Java conçu pour émuler la commande tree de Linux, avec des paramètres inspirés des commandes normalisées définies dans la RFC 959 pour l’envoi de données vers un serveur FTP.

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
## How to Test:

```bash
``
mvn package
java -jar TreeFtp.jar ftp.ubuntu.com
``