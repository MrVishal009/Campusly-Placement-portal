# GitHub upload and live deployment guide

This guide publishes the **Campusly Placement Portal** source to GitHub, then deploys the Spring Boot app and MySQL database on Railway. GitHub stores the source; Railway runs the application. GitHub Pages cannot run this Spring Boot backend or MySQL database.

## Part 1 — Put the project on GitHub

### 1. Download and extract the project

Download `campusly-github-bundle.zip` and extract it. Open the extracted folder. The folder you upload must contain `Dockerfile`, `pom.xml`, `docker-compose.yml`, `src`, and this guide directly at its top level. Do not upload only the ZIP file and do not leave all the project files one folder deeper.

### 2. Create an empty GitHub repository

1. Sign in at [GitHub](https://github.com/).
2. Select **New repository**.
3. Use a name such as `campusly-placement-portal`.
4. Choose **Private** or **Public**.
5. Leave **Add a README**, **.gitignore**, and **license** unchecked because the project already has these files.
6. Select **Create repository** and keep the page open to copy its HTTPS URL.

### 3. Push the extracted folder with Git

Install [Git for Windows](https://git-scm.com/downloads/win). You can also install [GitHub Desktop](https://desktop.github.com/), but the commands below use Git Bash. Open **Git Bash** in the extracted project folder and run:

In File Explorer, open the extracted folder, right-click an empty area, and choose **Open Git Bash here**. If Git reports that your name or email is missing during the commit, set your commit identity once with `git config --global user.name "Your Name"` and `git config --global user.email "you@example.com"`, then repeat the commit.

```bash
git init
git add .
git commit -m "Initial Campusly placement portal"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/campusly-placement-portal.git
git push -u origin main
```

Replace the URL with the HTTPS URL GitHub showed for your new repository. If Git asks you to sign in, complete its browser sign-in flow. Refresh the GitHub repository page; you should see `Dockerfile`, `pom.xml`, `src`, and the README.

The `.gitignore` excludes `.env` and uploaded resumes. Keep secrets and real student data out of GitHub. `.env.example` is a safe template, not a place to put real passwords.

## Part 2 — Deploy it live on Railway

### 4. Create a Railway project from GitHub

1. Create/sign in to a [Railway](https://railway.com/) account and connect it to GitHub.
2. Create a new project and choose **Deploy from GitHub repo** (or add a service from GitHub).
3. Select `campusly-placement-portal` and the `main` branch. Railway detects the root `Dockerfile` and builds the Spring Boot application.

### 5. Add the MySQL service

1. In the Railway project canvas, choose **New** → **Database** → **MySQL**.
2. Wait for the MySQL service to finish deploying.
3. Note the exact service name shown on the canvas. The variable references below use `MySQL`; if you renamed the service, replace `MySQL` with its exact name.

### 6. Set the app service variables

Open the **app service** (the GitHub service) → **Variables**. Add these variables. Use Railway’s reference-variable picker where available so the app uses the database’s private in-project connection:

| Variable | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USER` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `JWT_SECRET` | A newly generated random secret (at least 32 bytes; 64 random hexadecimal characters is a good choice) |
| `UPLOAD_DIR` | `/app/uploads` |
| `RAILWAY_RUN_UID` | `0` |

Do not paste the local development passwords from `.env.example` into a public deployment. Do not use `MYSQL_PUBLIC_URL` for the app-to-database connection; the private service references above keep database traffic inside the Railway project.

`RAILWAY_RUN_UID=0` is needed here because Railway mounts persistent volumes as root while the supplied container normally runs as a non-root user. It allows the app container to write uploaded resumes to the mounted directory. For a production system handling sensitive resumes, replace this simple local-storage setup with private object storage and a least-privilege access design.

### 7. Add persistent storage for resumes

1. In Railway, add a **Volume** and attach it to the app service.
2. Set its mount path to exactly `/app/uploads`.
3. Deploy/redeploy the app so it starts with the volume attached.

The MySQL service has its own persistent storage. The app volume is separate and stores uploaded PDF resumes. Without the app volume, files written inside the container may not survive a redeploy.

### 8. Deploy and generate a public URL

1. Review and apply Railway’s staged changes. Open the app service’s **Deployments** view and wait for the build and deployment to succeed.
2. Open the app service **Settings** → **Networking** and select **Generate Domain** (wording may vary slightly in the dashboard).
3. Open the generated `*.up.railway.app` URL. The Campusly page should load over HTTPS.
4. Create a student account using the **Sign in** button, switch to **Create an account**, and register. Public registration accepts `STUDENT` and `RECRUITER`; admin accounts are intentionally not self-registerable.

### 9. Confirm GitHub updates go live

After the repository is connected, push a new commit to the deployed branch. Railway watches the linked repository and automatically builds/deploys new commits. Check the deployment logs if a build fails; the most common setup errors are missing database references, a mismatched MySQL service name, or an invalid JWT secret.

## Important current limitations

- GitHub Pages alone is not a deployment target for this project because it only serves static files and cannot host the Java API or MySQL database.
- This project currently has a student dashboard and API foundations. Recruiter/admin dashboards, profile editing UI, and institution-specific verification still need development.
- A fresh database has no drives, users, or applications, so the live dashboard will be empty until data is added. Drive creation and candidate review are currently API operations, not finished recruiter screens.
- The app currently uses Hibernate schema auto-update for setup. Add database migrations, production backups, monitoring, and a review of file-storage/privacy requirements before using real candidate data.
- Hosting providers can charge for app runtime, storage, database use, and bandwidth. Review Railway’s current plan and usage page before deploying.

## Local preview (optional)

If Docker Desktop is installed, open a terminal in the extracted folder and run:

```bash
docker compose up --build
```

Then open [http://localhost:8080](http://localhost:8080). To stop the local stack, press `Ctrl+C` and run `docker compose down`. Avoid `docker compose down -v` unless you intentionally want to delete the local database and upload volumes.

## Official references

- [GitHub Docs: adding locally hosted code](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)
- [Railway Docs: deploying from a GitHub repository](https://docs.railway.com/services)
- [Railway Docs: MySQL](https://docs.railway.com/databases/mysql)
- [Railway Docs: variables and service references](https://docs.railway.com/variables)
- [Railway Docs: persistent volumes](https://docs.railway.com/volumes)
