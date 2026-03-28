# Otomotors

Spring Boot API plus a React UI for browsing car parts, looking up by ID, and **semantic search** over the same SQL Server data.

| Folder | What it is |
|--------|------------|
| `otomotors-backend` | REST API (Spring Boot, JDBC, OpenAI embeddings) |
| `otomotors-frontend` | React app (optional; talks to the API) |

---

## Database backup (not in this repo)

The seed database is shipped as **`VectorSearchDB.bak`** **separately** (for example **by email**), not committed to GitHub—too large for the repo and easier to pass around out of band.

After you receive the `.bak` file, restore it on your own SQL Server instance (see step 2 below).

---

## Prerequisites

- **SQL Server** (any edition you can restore into—Developer, Express, etc.) and **SSMS** (or another tool) to run **Restore Database**
- **JDK 17+** and **Maven** (or use the included Maven Wrapper in `otomotors-backend`)
- **Node.js** (only if you run the frontend)
- An **OpenAI API key** with access to embeddings (the backend uses **`text-embedding-3-large`** to turn search text into a vector)

---

## Steps to run

### 1) OpenAI API key

Semantic search embeds the user’s query at request time with **`text-embedding-3-large`**. Set:

| Environment variable | Purpose |
|----------------------|--------|
| **`OPENAI_API_KEY`** | OpenAI API key |

Alternatively (local dev only), you can put `openai.api.key=...` in  
`otomotors-backend/src/main/resources/application-local.properties`  
—that file is **gitignored**; copy ideas from `otomotors-backend/src/main/resources/application-example.properties`.

---

### 2) Restore SQL Server database and point the app at it

1. In **SSMS**: right-click **Databases** → **Restore Database…** → under **Device**, add **`VectorSearchDB.bak`** and restore (destination name is usually **`VectorSearchDB`** unless you rename it).
2. If restore complains about file paths, open the **Files** tab and move the data/log paths to folders that exist on your machine.
3. Set **`SPRING_DATASOURCE_URL`** to a JDBC URL that matches **your server** and **database name**, for example:

   ```text
   jdbc:sqlserver://localhost;databaseName=VectorSearchDB;encrypt=true;trustServerCertificate=true
   ```

   Use your real host or named instance (e.g. `localhost\SQLEXPRESS`) if it differs.

---

### 3) SQL authentication vs Windows integrated auth

| Situation | What to set |
|-----------|-------------|
| **SQL login** | `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` |
| **Windows integrated auth** | Leave **both** username and password **unset** (empty). The backend adds integrated security when both are blank. You still need the JDBC auth setup described in `otomotors-backend/src/main/resources/application.properties` (native DLL / `mvnw` and `target/natives`) for integrated security on Windows. |

---

### 4) Run the backend (and optionally the frontend)

**Backend** (from `otomotors-backend`):

- **macOS / Linux:** `./mvnw spring-boot:run`
- **Windows:** `mvnw.cmd spring-boot:run`

**Frontend** (optional, from `otomotors-frontend`):

```bash
npm install
npm start
```

The dev server expects the API on **`http://localhost:8080`** (Create React App **proxy** in `package.json`). If the API runs elsewhere, set **`REACT_APP_API_BASE`** to that origin (including scheme and port).

---

## API overview

| What | HTTP | Notes |
|------|------|--------|
| Paged list | `GET /api/parts?page=0&size=20` | Paginated `CarPart` rows |
| By ID | `GET /api/parts/{id}` | Single `CarPart` |
| Semantic search | `POST /api/search` | JSON body: `{"query":"...","topK":10}` — hits include **`score`** plus part fields |

Main table: **`dbo.CarParts`** (see backend `CarPartRepository`).

---

## Configuration reference

| Variable | Role |
|----------|------|
| `OPENAI_API_KEY` | Embeddings for **search queries** |
| `SPRING_DATASOURCE_URL` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | Optional SQL user |
| `SPRING_DATASOURCE_PASSWORD` | Optional SQL password |

**Never commit** API keys or production connection strings. Use environment variables or local-only `application-local.properties`.

---

## License

Add a license file if you want this repo to be clearly open source (e.g. MIT).
