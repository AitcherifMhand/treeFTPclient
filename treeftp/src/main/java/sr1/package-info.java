/**
 * Package principal du client FTP TreeFTP.
 * 
 * <p>Ce package contient les classes principales pour la connexion et 
 * l'interaction avec un serveur FTP. Il implémente un client FTP capable 
 * de parcourir récursivement l'arborescence d'un serveur et d'afficher 
 * les résultats en mode texte ou JSON.</p>
 * 
 * <p>Classes principales :</p>
 * <ul>
 *   <li>{@link sr1.Client} - Gère la connexion au serveur FTP et les opérations</li>
 *   <li>{@link sr1.Main} - Point d'entrée de l'application</li>
 * </ul>
 * 
 * <p>Le client supporte les fonctionnalités suivantes :</p>
 * <ul>
 *   <li>Connexion avec retry automatique</li>
 *   <li>Parcours DFS (Depth-First Search)</li>
 *   <li>Parcours BFS (Breadth-First Search)</li>
 *   <li>Export JSON de l'arborescence</li>
 *   <li>Gestion des erreurs de connexion</li>
 * </ul>
 * 
 * @author Ait Cherif M'hand
 */
package sr1;