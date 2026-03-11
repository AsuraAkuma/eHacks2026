# Uploads Directory

This directory stores uploaded files from user registrations (resumes, profile pictures, etc.).

## Setup

Ensure this directory has proper permissions for the Docker container:

```bash
chmod 777 uploads
```

## File Types

- **Resumes**: `.pdf`, `.doc`, `.docx`
- **Profile Pictures**: `.png`, `.jpg`, `.jpeg`

## Important Notes

- This directory is mounted as a Docker volume in `docker-compose.yml`
- Files in this directory are ignored by git (see `.gitignore`)
- The Spring Boot application runs as the `spring` user and needs write access
