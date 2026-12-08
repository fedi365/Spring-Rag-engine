# 🛠️ Environment Setup & Execution Guide

Ce document explique comment configurer l'environnement de développement du projet, basculer entre différentes versions de Java, charger les variables d'environnement depuis `.env` et démarrer l'application Spring Boot.

---

## 1. Switch Java Version (Java 8 / Java 21)

Il est possible d'utiliser plusieurs versions de Java sur la même machine. On peut sélectionner la version nécessaire selon le projet, sans modifier la configuration globale de Windows.

### A. Switch to Java 8 (Amazon Corretto)

```powershell
$env:JAVA_HOME = "C:\Users\User\.jdks\corretto-1.8.0_452-1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

**Explication :**

- `$env:JAVA_HOME` : définit le répertoire d'installation du JDK utilisé par le projet.
- `$env:Path` : ajoute le dossier `bin` du JDK au début du PATH.
- Placer le nouveau chemin au début permet de donner la priorité à cette version de Java lorsque Windows recherche une commande.

### B. Switch to Java 21 (Microsoft OpenJDK)

```powershell
$env:JAVA_HOME = "C:\Users\User\.jdks\ms-21.0.6"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

**Explication :**

Les commandes sont identiques à celles de Java 8. Seul le chemin du JDK change.

En définissant `JAVA_HOME` et en modifiant `Path`, le terminal utilise désormais Java 21.

> **Important :** ces modifications sont temporaires. Elles s'appliquent uniquement au terminal PowerShell actuel et ne modifient pas les variables d'environnement globales de Windows.

---

## 2. Verify Java Configuration

Après avoir sélectionné une version de Java, il est recommandé de vérifier que tous les outils utilisent la bonne configuration.

```powershell
java -version
javac -version
mvn -version
```

**Explication :**

| Commande | Rôle |
|---|---|
| `java -version` | Affiche la version de la JVM utilisée pour exécuter les applications Java. |
| `javac -version` | Affiche la version du compilateur Java. |
| `mvn -version` | Affiche la version de Maven et surtout la version de Java utilisée par Maven. |

**Pourquoi vérifier les trois ?**

Il est possible d'avoir plusieurs installations Java sur la machine. La vérification permet de détecter une mauvaise configuration du PATH ou de JAVA_HOME.

Pour Maven, vérifie notamment la ligne :

```text
Java version: 21.0.6
Java home: C:\Users\User\.jdks\ms-21.0.6
```

---

## 3. Load Environment Variables (.env)

Le fichier `.env` contient les variables de configuration nécessaires au projet, comme les clés API et les paramètres des services externes.

Dans Git Bash (MINGW64), utilise les commandes suivantes :

```bash
set -a
source .env
set +a
```

**Explication :**

| Commande | Rôle |
|---|---|
| `set -a` | Active l'export automatique des variables définies dans le shell. |
| `source .env` | Exécute le fichier `.env` dans le shell actuel et charge ses variables. |
| `set +a` | Désactive l'export automatique après le chargement. |

**Pourquoi utiliser `set -a` ?**

Sans `set -a`, les variables définies dans `.env` ne sont pas nécessairement exportées vers les processus enfants.

Avec `set -a`, les variables deviennent disponibles pour les applications lancées depuis ce terminal, notamment Maven et Spring Boot.

### Test de chargement

Pour vérifier que la clé API est bien chargée :

```bash
echo $OPENROUTER_API_KEY
```

Pour éviter d'afficher la clé complète dans le terminal :

```bash
if [ -n "$OPENROUTER_API_KEY" ]; then
    echo "OPENROUTER_API_KEY loaded successfully"
else
    echo "OPENROUTER_API_KEY not found"
fi
```

> **Security:** Ne partage jamais le fichier `.env` et ne publie jamais tes clés API sur GitHub. Ajoute `.env` dans `.gitignore`.

---

## 4. Run Spring Boot Application

Une fois Java configuré et les variables d'environnement chargées, tu peux démarrer l'application.

```bash
mvn spring-boot:run
```

**Explication :**

- `mvn` : exécute Apache Maven.
- `spring-boot:run` : utilise le plugin Spring Boot Maven pour compiler et démarrer l'application.
- Maven utilise la version de Java configurée dans l'environnement du terminal.

**Processus simplifié :**

1. Maven lit le fichier `pom.xml`.
2. Il vérifie les dépendances du projet.
3. Il compile les fichiers Java si nécessaire.
4. Il démarre l'application Spring Boot.
5. L'application récupère les variables d'environnement disponibles.

---

## 5. Complete Workflow

Voici l'ordre recommandé pour démarrer le projet avec Java 21 :

```powershell
# Step 1: Select Java 21
$env:JAVA_HOME = "C:\Users\User\.jdks\ms-21.0.6"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# Step 2: Verify Java and Maven
java -version
javac -version
mvn -version
```

Puis dans Git Bash :

```bash
# Step 3: Load environment variables
set -a
source .env
set +a

# Step 4: Verify API key
if [ -n "$OPENROUTER_API_KEY" ]; then
    echo "API Key loaded successfully"
else
    echo "API Key not found"
fi

# Step 5: Start Spring Boot
mvn spring-boot:run
```

---

## 6. Important Notes

