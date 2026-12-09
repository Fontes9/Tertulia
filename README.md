# Tertúlia

![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?logo=firebase&logoColor=black)
![Licença](https://img.shields.io/badge/Licen%C3%A7a-MIT-blue)

Aplicação Android para gestão colaborativa de **clubes de leitura** em tempo real, construída em **Kotlin**, **Jetpack Compose**, **Hilt** e **Firebase (Authentication + Cloud Firestore)**. Permite a grupos de leitores criar clubes, partilhar acesso e gerir listas de livros sugeridos e concluídos.

## Índice

- [Pré-requisitos e instalação](#pré-requisitos-e-instalação)
- [Como usar](#como-usar)
- [Modelo de dados e segurança (Firestore)](#modelo-de-dados-e-segurança-firestore)
- [Contribuição e licença](#contribuição-e-licença)

## Pré-requisitos e instalação

### Dependências necessárias

- **Android Studio** (versão recente com suporte a AGP 9.x, Kotlin e Jetpack Compose)
- **JDK 17+** (incluído no Android Studio)
- **Android SDK** com API 24+ (emulador ou dispositivo físico)
- Projeto ativo na **Firebase Console** com **Authentication (Email/Password)** e **Cloud Firestore** ativados

### Instalação e configuração

1. Clone o repositório:

```bash
git clone https://github.com/Fontes9/Tertulia.git
cd Tertulia
```

2. Configure o Firebase:
   - Na [Firebase Console](https://console.firebase.google.com/), adicione uma aplicação Android com o pacote **`com.upca.tertulia`**.
   - Transfira o ficheiro `google-services.json` e coloque-o em `app/google-services.json` (este ficheiro está ignorado no `.gitignore` por segurança).
3. Compile o projeto:

No Windows (PowerShell/CMD):

```powershell
.\gradlew.bat :app:assembleDebug
```

No macOS/Linux:

```bash
./gradlew :app:assembleDebug
```

Em alternativa, abra a pasta `Tertulia` no **Android Studio**, faça **Sync Project with Gradle Files** e clique em **Run**.

## Como usar

1. **Autenticação**: inicie sessão ou crie conta com email e palavra-passe.
2. **Clubes de leitura**: crie um novo clube com nome e descrição, ou selecione um clube existente.
3. **Gestão de livros**: dentro de cada clube, adicione livros (título, autor, número de páginas e quem sugeriu) e marque-os como concluídos à medida que o grupo termina a leitura.

## Modelo de dados e segurança (Firestore)

### Coleções

- `users/{uid}` — `id`, `name`, `email`
- `clubs/{clubId}` — `name`, `description`, `owners: List<String>`
- `clubs/{clubId}/books/{bookId}` — `title`, `author`, `pages`, `suggestedBy`, `finished`

### Regras de segurança recomendadas

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }

    match /clubs/{clubId} {
      allow create: if request.auth != null
                    && request.auth.uid in request.resource.data.owners;
      allow read, update, delete: if request.auth != null
                                  && request.auth.uid in resource.data.owners;

      match /books/{bookId} {
        allow read, write: if request.auth != null
                           && request.auth.uid in get(/databases/$(database)/documents/clubs/$(clubId)).data.owners;
      }
    }
  }
}
```

## Contribuição e licença

### Contribuição

1. Abra uma *issue* para reportar problemas ou propor novas funcionalidades.
2. Faça *fork* do repositório e crie uma *branch* para a sua alteração (`git checkout -b feature/minha-melhoria`).
3. Submeta um *Pull Request* com uma descrição clara das alterações.

### Licença

Este projeto está disponível sob a licença **MIT**.

## Persistência Local (Room) e Cache Offline (OkHttp)

Além do backend em **Firebase**, a app integra **Room (SQLite)** e **OkHttp**:

- **Entidades (`local/`)**:
  - `FavoriteBookEntity` (`favorite_books`): guarda favoritos/bookmarks de livros (de clubes ou da pesquisa Open Library) localmente no dispositivo.
  - `CachedBookEntity` (`cached_books`): guarda em cache offline os resultados de pesquisa obtidos via **OkHttp** na API pública **Open Library** (`https://openlibrary.org/search.json`).
- **DAO (`local/BookDao.kt`)**: queries `suspend` (`@Query`, `@Insert`, `@Delete`) executadas em `Dispatchers.IO`.
- **Database Singleton (`local/TertuliaDatabase.kt`)**: instância única via `companion object` (`@Volatile` + `synchronized`) e injetada como `@Singleton` em `AppModule.kt`.
- **Ecrãs**:
  - **Explorar** (`ui/explore/ExploreBooksView.kt`): pesquisa livros com OkHttp e usa Room automaticamente como cache offline quando não há ligação à rede.
  - **Favoritos** (`ui/favorites/FavoritesView.kt`): lista e permite remover favoritos guardados localmente no Room.
