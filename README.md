<div align="center">

# 👍 MiniFaceBook

**Post it. Like it. Talk about it.**
A tiny social network where every like and comment is saved for real.

</div>

---

## ✨ What it does

- 📝 Publish posts (text + optional image)
- ❤️ Like / unlike, one like per user per post
- 💬 Comment, edit and delete your own comments
- 🔄 Everything is stored in the database, so a refresh never loses anything

## 🧰 Stack

| Layer | Tech |
|---|---|
| Frontend | Angular (standalone components, Signals, RxJS) |
| Backend | Java, Spring Boot, Spring Web |
| Data | Spring Data JPA + relational DB |
| Ports | UI `:4200` · API `:8086` |

## 🏗️ Architecture

```mermaid
flowchart LR
    UI["🖥️ Angular<br/>Feed · Post detail"] -->|HTTP / JSON| API["🌐 Controllers"]
    API --> SVC["⚙️ Services<br/>business rules"]
    SVC --> REPO["📦 Repositories"]
    REPO --> DB[("🗄️ Database")]
```

**Like flow:** click ❤️ → UI updates instantly → `POST /posts/{id}/like` → saved in DB → list re-fetched → UI matches the database (rolls back on error).

## 🔌 API

| | Endpoint | Result |
|---|---|---|
| `GET` | `/posts/post/{postId}` | likes of a post |
| `POST` | `/posts/{postId}/like?userId=` | `200` liked · `409` already liked |
| `DELETE` | `/posts/{postId}/like?userId=` | `200` removed · `404` none |
| `GET` | `/comments/post/{postId}` | comments of a post |
| `POST` | `/comments?userId=&postId=` | `201` created |
| `PUT` | `/comments/{id}?content=` | updated comment |
| `DELETE` | `/comments/{id}` | `204` deleted · `404` |

## 🐛 Problems solved

| Problem | Fix |
|---|---|
| Likes never showed | Angular called `/posts/{id}` instead of `/posts/post/{id}` |
| Likes and comments only lived in the browser | Feed now loads them from the API and re-syncs after each action |
| Textarea fought itself | `ngModel` + `[value]` conflict replaced by one signal binding |
| "5m ago" never worked | `LocalDate` → `LocalDateTime` for comments |
| API gave no useful answers | Controllers return `201 / 204 / 404 / 409` |
| Double clicks = double comments | Pending flags disable the buttons while sending |

## ⚠️ To do next

- Change `Comment.dateCreation` to `LocalDateTime` in the **entity** too
- Break JSON loops (`Post ↔ Like/Comment`) with `@JsonIgnoreProperties`
- Move `http://localhost:8086` into `environment.ts`
- Add real auth: `userId` is currently sent by the client, and the backend doesn't check comment ownership

## ▶️ Run it

```bash
./mvnw spring-boot:run      # API  → :8086
ng serve                    # UI   → :4200
```
