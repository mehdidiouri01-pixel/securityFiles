# Secure File Service

Application web permettant d'uploader des fichiers et de les télécharger 
en toute sécurité, après analyse antivirus automatique.

## Ce que fait l'application

1. L'utilisateur uploade un fichier via l'interface web
2. Le fichier est stocké et analysé automatiquement par un antivirus (ClamAV)
3. Si le fichier est sain, il devient téléchargeable
4. Si le fichier est infecté, il est supprimé automatiquement

## Technologies utilisées

- **Backend** : Java 21 / Spring Boot
- **Frontend** : React / TypeScript
- **Base de données** : PostgreSQL
- **Stockage des fichiers** : MinIO
- **Antivirus** : ClamAV
- **Orchestration** : Docker Compose

## Lancement du projet

### Prérequis
- Java 21+
- Node.js 18+
- Docker Desktop

### Démarrage
```bash
# 1. Lancer les services (base de données, stockage, antivirus)
docker compose up -d

# 2. Lancer le backend
cd backend
./mvnw spring-boot:run

# 3. Lancer le frontend
cd frontend
npm install
npm start
```

L'application est accessible sur **http://localhost:3000**

## API

| Méthode | Endpoint | Description |
|---|---|---|
| `POST` | `/api/files/upload` | Uploader un fichier |
| `GET` | `/api/files` | Lister les fichiers |
| `GET` | `/api/files/{id}/download` | Télécharger un fichier sain |

## Pistes d'amélioration

- Ajouter une authentification des utilisateurs
- Remplacer le rafraîchissement automatique par des WebSockets
- Ajouter des tests unitaires et d'intégration
- Ajouter de la pagination sur la liste des fichiers