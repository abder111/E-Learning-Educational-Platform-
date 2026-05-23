# 📚 Documentation du Projet

Ce dossier contient la documentation technique complète du projet.

## 📄 Fichiers

| Fichier | Description |
|---------|-------------|
| `rapport_projet.tex` | Rapport LaTeX complet (~30 pages) |
| `rapport_projet.pdf` | Version PDF compilée (à générer) |

## 🔧 Compilation du Rapport LaTeX

### Option 1 : Overleaf (Recommandé)

1. Aller sur [Overleaf.com](https://www.overleaf.com)
2. Créer un nouveau projet
3. Uploader le fichier `rapport_projet.tex`
4. Compiler automatiquement

### Option 2 : Compilation Locale

#### Prérequis
- Installation LaTeX (TeX Live, MiKTeX, ou MacTeX)
- Packages requis : `tikz`, `pgfplots`, `listings`, `tcolorbox`, `fontawesome5`

#### Commandes
```bash
# Compilation simple
pdflatex rapport_projet.tex

# Compilation complète (avec table des matières)
pdflatex rapport_projet.tex
pdflatex rapport_projet.tex
```

### Option 3 : VS Code avec LaTeX Workshop

1. Installer l'extension "LaTeX Workshop"
2. Ouvrir `rapport_projet.tex`
3. Appuyer sur `Ctrl+Alt+B` pour compiler

## 📋 Contenu du Rapport

Le rapport de ~30 pages couvre :

1. **Introduction** - Contexte et objectifs
2. **Technologies Utilisées** - Stack technique complet
3. **Structure du Code** - Organisation des packages
4. **Couche IA** - AgentIA, RAGEngine, GroqClient
5. **Modèle de Données** - Entités JPA et relations
6. **Couche Services** - Logique métier et difficulté adaptative
7. **Sécurité** - Spring Security et autorisations
8. **Interface Utilisateur** - Templates Thymeleaf
9. **Déploiement** - Docker et Docker Compose
10. **Patrons de Conception** - Patterns utilisés
11. **Conclusion** - Bilan et améliorations

## 📊 Diagrammes Inclus

- Architecture en couches (TikZ)
- Pipeline RAG (TikZ)
- Diagramme entité-relation (TikZ)
- Algorithme de difficulté adaptative (TikZ)
- Arborescence des packages (TikZ)

## 🎨 Style du Document

- Police professionnelle
- Couleurs cohérentes (bleu primaire, vert secondaire, orange accent)
- Blocs de code avec coloration syntaxique
- Boîtes de notes et avertissements
- Table des matières avec liens
