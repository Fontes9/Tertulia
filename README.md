# Tertúlia

Aplicação Android (Kotlin + Jetpack Compose + Hilt) para gestão colaborativa de **clubes de leitura** com backend em **Firebase (Auth + Cloud Firestore)**, estruturada com base no projeto de referência `AnyList`.

## Modelo de dados (Cloud Firestore)

- `users/{uid}`
  - `id: String`
  - `name: String`
  - `email: String`
- `clubs/{clubId}`
  - `name: String`
  - `description: String`
  - `owners: List<String>` (lista de `uid` dos leitores com acesso ao clube)
- `clubs/{clubId}/books/{bookId}` (subcoleção)
  - `title: String`
  - `author: String`
  - `pages: Int`
  - `suggestedBy: String`
  - `finished: Boolean`

## Configurar Firebase (pode reutilizar o mesmo projeto Firebase)

1. Na [Firebase Console](https://console.firebase.google.com/), abra o projeto Firebase já criado (onde **Authentication Email/Password** e **Cloud Firestore** já estão ativos).
2. Clique em **Definições do projeto** (ícone de engrenagem) → **As suas apps** → **Adicionar app** → **Android**.
3. Introduza o nome do pacote **`com.upca.tertulia`** e registe a app.
4. Transfira o novo `google-services.json` e substitua `Tertulia/app/google-services.json`.
5. No Android Studio, abra a pasta `Tertulia`, faça **Sync Project with Gradle Files** e execute (**Run ▶**).

### Regras de segurança recomendadas (Cloud Firestore)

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
