# Deployment

## Production Workflow

Production deployment is handled by GitHub Actions in two stages:

1. `CI` runs on pushes to `main`
2. `Deploy` runs only after the `CI` workflow completes successfully on `main`

Both production deploy jobs target the GitHub `production` environment.

## Backend Deployment

The backend deploy job:

- connects to the server over SSH using `appleboy/ssh-action@v1.2.0`
- validates required secrets before execution
- resolves a usable backend deploy directory on the remote host
- detects Docker and Compose support
- builds the backend image
- restarts backend containers with Compose

Backend production deployment assumes the remote host already contains the backend files needed for Docker build and Compose execution.

## Frontend Deployment

The frontend deploy job:

- builds the Angular frontend in GitHub Actions
- installs `sshpass` on the runner
- streams the built frontend files to the remote host with `tar` over SSH
- stages files in `/tmp` on the remote machine
- temporarily changes ownership of the target directory to `<deploy-user>:root`
- replaces files directly inside the configured target directory
- restores ownership to `root:root` after deployment

This approach avoids reliance on remote `rsync` availability and reduces permission conflicts in the live web root.

## Required Secrets

Typical backend secrets:

- `BACKEND_DEPLOY_HOST`
- `BACKEND_DEPLOY_USER`
- `BACKEND_DEPLOY_SSH_KEY`
- `BACKEND_DEPLOY_SSH_PASSPHRASE`
- `BACKEND_DEPLOY_PATH`

Typical frontend secrets:

- `FRONTEND_DEPLOY_HOST`
- `FRONTEND_DEPLOY_PORT`
- `FRONTEND_DEPLOY_USER`
- `FRONTEND_DEPLOY_PASSWORD`
- `FRONTEND_DEPLOY_PATH`

## Local Docker Example

For local backend container-based development:

```bash
cd server
docker compose up -d --build
```

Provide real environment values through shell environment variables or a private `.env` file that is not committed.