/**
 * Package contenant les structures de données et algorithmes de parcours d'arborescence.
 * 
 * <p>Ce package fournit les classes nécessaires pour représenter et parcourir 
 * l'arborescence d'un serveur FTP. Il supporte deux algorithmes de parcours :
 * DFS (Depth-First Search) et BFS (Breadth-First Search).</p>
 * 
 * <p>Structures de données :</p>
 * <ul>
 *   <li>{@link sr1.tree.TreeNode} - Représente un nœud (fichier ou répertoire)</li>
 *   <li>{@link sr1.tree.NodeType} - Enumération des types de nœuds</li>
 *   <li>{@link sr1.tree.Tree} - Implémente les algorithmes de parcours</li>
 * </ul>
 * 
 * <p>Fonctionnalités :</p>
 * <ul>
 *   <li>Parcours en profondeur (DFS) - exploration récursive</li>
 *   <li>Parcours en largeur (BFS) - exploration niveau par niveau</li>
 *   <li>Affichage textuel style "tree" Linux</li>
 *   <li>Export JSON via {@link sr1.tree.JSONTreeBuilder}</li>
 *   <li>Limitation de profondeur configurable</li>
 *   <li>Filtrage par type (fichiers/répertoires)</li>
 * </ul>
 *
 * }</pre>
 * @author Ait Cherif M'hand
 */
package sr1.tree;