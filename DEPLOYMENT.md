# TestPilot AI — AWS Deployment Guide

> **Note:** The current live deployment runs on **Render** (Docker web service, auto-deploying from GitHub `main`) with **Aiven for MySQL** (TLS). The AWS EC2 steps below are kept as an optional alternative guide and are not currently used.

Step-by-step guide to deploy **TestPilot AI** to an **AWS EC2 (Ubuntu)** instance using Docker, Docker Compose, and GitHub Actions CD.

> **Cost tip:** For the lowest cost (AWS Free Tier), run **MySQL in Docker** on the same EC2 instance using the included `docker-compose.yml`. Use **AWS RDS MySQL** when you want managed backups, patching, and separation of compute and database.

---

## 1. Launch an AWS EC2 Instance

1. Open **AWS Console → EC2 → Launch instance**.
2. Configure:
   - **Name:** `testpilot-ai`
   - **AMI:** Ubuntu Server 24.04 LTS (or 22.04 LTS), 64-bit (x86)
   - **Instance type:** `t2.micro` or `t3.micro` *(Free Tier eligible)*
   - **Key pair:** Create a new RSA `.pem` key pair (save it safely; you will need it for SSH and the `EC2_SSH_KEY` GitHub Secret).
   - **Storage:** `20 GiB gp3` *(still within the 30 GiB Free Tier allowance)*
3. Configure **Network settings → Firewall (Security Group)** inbound rules:

| Type | Port | Source | Purpose |
|---|---|---|---|
| SSH | `22` | **My IP** *(add GitHub Actions access only if needed, or restrict later)* | SSH login & CD deploy |
| HTTP | `80` | `0.0.0.0/0` | Web traffic (if using Nginx) |
| HTTPS | `443` | `0.0.0.0/0` | TLS traffic (if using Let's Encrypt) |
| Custom TCP | `8080` | `0.0.0.0/0` | Direct app access *(remove this rule once Nginx is set up)* |

> **Never** open port `3306` (MySQL) to `0.0.0.0/0`.

4. Click **Launch instance**, then note the instance's **Public IPv4 address**.

> **Note for GitHub Actions SSH:** If `EC2` blocks port `22` from dynamic GitHub runner IPs, either temporarily allow `0.0.0.0/0` for `22` during setup/deploys (with key-only SSH and fail2ban) or use AWS Systems Manager (SSM) / a self-hosted runner.

---

## 2. Connect & Install Docker on EC2

From your terminal (replace path and IP):

```bash
chmod 400 /path/to/your-key.pem
ssh -i /path/to/your-key.pem ubuntu@YOUR_EC2_PUBLIC_IP
```

Install Docker Engine and the Docker Compose plugin:

```bash
sudo apt-get update && sudo apt-get upgrade -y
sudo apt-get install -y ca-certificates curl gnupg

sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Allow running docker without sudo
sudo usermod -aG docker ubuntu
newgrp docker

# Verify
docker --version
docker compose version
```

### Recommended on `t2.micro` / `t3.micro` (1 GB RAM): Add 2 GB Swap

Running Spring Boot + MySQL 8 in 1 GB RAM can hit OOM without swap:

```bash
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
free -h
```

---

## 3. Database Setup (Choose Option A or Option B)

### Option A: MySQL in Docker (Recommended for Free Tier / Lowest Cost)

No extra AWS service needed — `docker-compose.yml` already includes:
- `mysql:8.0` with a persistent named volume (`mysql_data`)
- Port bound to `127.0.0.1:3306` only (never exposed publicly)
- Healthcheck + `depends_on: condition: service_healthy`

Skip straight to **Section 4**.

### Option B: Amazon RDS MySQL (Managed Database)

1. Open **AWS Console → RDS → Create database**.
2. Choose:
   - **Creation method:** Standard create
   - **Engine:** MySQL (`8.0.x`)
   - **Template:** Free tier
   - **DB instance identifier:** `testpilot-ai-db`
   - **Master username:** `testpilot_admin` *(avoid default `admin`)*
   - **Master password:** Generate a strong password and store it securely.
   - **Instance class:** `db.t3.micro` or `db.t4g.micro`
   - **Public access:** **No** (EC2 reaches RDS inside the same VPC)
   - **VPC security group:** Create a new security group `testpilot-rds-sg`
   - **Initial database name** *(under Additional configuration)*: `testpilotai`
3. Edit `testpilot-rds-sg` **Inbound rules**:
   - Type: `MYSQL/Aurora` (port `3306`)
   - Source: Select your **EC2 security group ID** (e.g., `sg-xxxxxxxxx`), **not** `0.0.0.0/0`.
4. After RDS status becomes **Available**, copy its **Endpoint** (e.g., `testpilot-ai-db.xxxx.ap-south-1.rds.amazonaws.com`).
5. When running against RDS instead of the bundled MySQL container, create a `docker-compose.rds.yml` in `/opt/testpilot-ai` containing only the `app` service (pointing `DB_URL` directly to your RDS endpoint with `useSSL=true&requireSSL=true` or standard TLS), and start it with `docker compose -f docker-compose.rds.yml up -d`.

Example `docker-compose.rds.yml`:

```yaml
services:
  app:
    image: ${APP_IMAGE}
    restart: unless-stopped
    env_file:
      - .env
    ports:
      - "${SERVER_PORT:-8080}:${SERVER_PORT:-8080}"
```

*(With `DB_URL=jdbc:mysql://YOUR_RDS_ENDPOINT:3306/testpilotai?useSSL=true&serverTimezone=UTC`, `DB_USERNAME`, and `DB_PASSWORD` set in `.env`.)*

---

## 4. Set Environment Variables & Start the App

Create the app directory on EC2 (matches the default `EC2_APP_DIR` in `.github/workflows/cd.yml`):

```bash
sudo mkdir -p /opt/testpilot-ai
sudo chown ubuntu:ubuntu /opt/testpilot-ai
cd /opt/testpilot-ai
```

Upload `docker-compose.yml` from your repo (or copy its contents into `/opt/testpilot-ai/docker-compose.yml`):

```bash
# Run this from your local machine inside the TestPilotAI project folder
scp -i /path/to/your-key.pem docker-compose.yml .env.example ubuntu@YOUR_EC2_PUBLIC_IP:/opt/testpilot-ai/
```

Back on EC2, create `.env` with strong real secrets and lock down file permissions:

```bash
cd /opt/testpilot-ai
cp .env.example .env
nano .env
chmod 600 .env
```

Fill in at minimum:

```dotenv
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
APP_IMAGE=YOUR_DOCKERHUB_USERNAME/testpilot-ai:latest

MYSQL_ROOT_PASSWORD=<strong-unique-password>
MYSQL_DATABASE=testpilotai
MYSQL_USER=testpilot_user
MYSQL_PASSWORD=<strong-unique-password>

DB_URL=jdbc:mysql://mysql:3306/testpilotai?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=testpilot_user
DB_PASSWORD=<same-as-MYSQL_PASSWORD>

JPA_DDL_AUTO=update
JPA_SHOW_SQL=false
GEMINI_API_KEY=<your-gemini-api-key>
```

> Never commit `.env` to Git, and never paste secrets into screenshots or logs.

Log in to Docker Hub on EC2 (if your image is private) and pull/start the stack:

```bash
docker login
docker compose pull
docker compose up -d --no-build
docker compose ps
```

*(Until your first GitHub Actions CD run pushes an image to Docker Hub, you can also push a local image or trigger the **CD** workflow manually with **workflow_dispatch** once GitHub Secrets are configured.)*

---

## 5. Configure GitHub Secrets for Automated CD

In your GitHub repository → **Settings → Secrets and variables → Actions**, add:

- `DOCKERHUB_USERNAME` — Docker Hub username
- `DOCKERHUB_TOKEN` — Docker Hub Access Token (Read & Write)
- `EC2_HOST` — EC2 Public IPv4 or domain name
- `EC2_USER` — `ubuntu`
- `EC2_SSH_KEY` — Full contents of your `.pem` file
- `EC2_PORT` *(optional, defaults to `22`)*
- `EC2_APP_DIR` *(optional, defaults to `/opt/testpilot-ai`)*

Every push to `main` will run `CI` → and only if tests pass, `CD` builds the Docker image, pushes it, SSHes into EC2, pulls the new image tag, restarts `docker compose`, and checks `/actuator/health`.

---

## 6. Optional: Nginx Reverse Proxy & HTTPS (Let's Encrypt)

Install Nginx and Certbot:

```bash
sudo apt-get install -y nginx certbot python3-certbot-nginx
```

Create `/etc/nginx/sites-available/testpilot-ai` (replace `your-domain.com` with your domain, or `_` if testing with IP only):

```nginx
server {
    listen 80;
    server_name your-domain.com;

    client_max_body_size 10M;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Enable the site and reload Nginx:

```bash
sudo ln -s /etc/nginx/sites-available/testpilot-ai /etc/nginx/sites-enabled/
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo systemctl reload nginx
```

Once your domain's DNS **A record** points to `YOUR_EC2_PUBLIC_IP`, enable HTTPS with Let's Encrypt:

```bash
sudo certbot --nginx -d your-domain.com
sudo certbot renew --dry-run
```

After verifying HTTPS works, remove the public port `8080` rule from your EC2 Security Group so all public traffic goes through Nginx on `80`/`443`.

---

## 7. Verify the Live App & Health Endpoint

Check container status and logs on EC2:

```bash
cd /opt/testpilot-ai
docker compose ps
docker compose logs -f --tail=100 app
```

Verify from your browser or `curl`:

```bash
# Health endpoint (expected: {"status":"UP"})
curl http://YOUR_DOMAIN_OR_IP/actuator/health
# Or directly on port 8080 if not using Nginx:
curl http://YOUR_EC2_PUBLIC_IP:8080/actuator/health

# Info endpoint (safe metadata only)
curl http://YOUR_DOMAIN_OR_IP/actuator/info

# Verify sensitive Actuator endpoints are disabled (expected: HTTP 404)
curl -i http://YOUR_DOMAIN_OR_IP/actuator/env
```

Open `http://YOUR_EC2_PUBLIC_IP:8080/` (or `https://your-domain.com/`) in your browser to verify the TestPilot AI dashboard loads cleanly.
