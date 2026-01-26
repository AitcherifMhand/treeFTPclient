/**
 * Package contenant l'implémentation du pattern Command pour les opérations FTP.
 * 
 * <p>Ce package implémente le Design Pattern Command pour encapsuler toutes 
 * les commandes FTP (USER, PASS, LIST, CWD, etc.) dans des classes distinctes.
 * Chaque commande hérite de la classe abstraite {@link sr1.commands.Commands} 
 * et implémente la méthode {@code execute()}.</p>
 * 
 * <p>Avantages de cette architecture :</p>
 * <ul>
 *   <li>Séparation des responsabilités</li>
 *   <li>Facilité de maintenance et d'extension</li>
 *   <li>Réutilisabilité du code</li>
 *   <li>Testabilité accrue</li>
 * </ul>
 * 
 * <p>Commandes disponibles :</p>
 * <ul>
 *   <li>{@link sr1.commands.UserCommand} - Authentification (nom d'utilisateur)</li>
 *   <li>{@link sr1.commands.PassCommand} - Authentification (mot de passe)</li>
 *   <li>{@link sr1.commands.ListCommand} - Liste les fichiers/répertoires</li>
 *   <li>{@link sr1.commands.CwdCommand} - Change de répertoire</li>
 *   <li>{@link sr1.commands.CdupCommand} - Remonte au répertoire parent</li>
 *   <li>{@link sr1.commands.PwdCommand} - Affiche le répertoire courant</li>
 *   <li>{@link sr1.commands.PasvCommand} - Active le mode passif</li>
 *   <li>{@link sr1.commands.QuitCommand} - Ferme la connexion</li>
 * </ul>
 * 
 * @author Ait Cherif M'hand
 */
package sr1.commands;