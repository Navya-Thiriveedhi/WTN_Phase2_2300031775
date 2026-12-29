# Beginner Guide: Deploy ExamPulse on an Azure Ubuntu VM

This guide deploys the entire stack (React + Caddy HTTPS, Eureka, API Gateway, all 6 Spring Boot microservices, MySQL 8, and Kafka) with a single `docker compose up -d --build` command.

- **Public ports:** ONLY `80` (HTTP) and `443` (HTTPS) via Caddy.
- **Private ports:** MySQL (`3306`), Kafka (`9092`), Eureka (`8761`), API Gateway (`8090`), and all 6 services (`8081–8086`) stay strictly inside Docker's private network (`exam-net`).
- **Memory budget:** Total container limits are ~**5.3 GB**, comfortably fitting in an **8 GB RAM VM**.

---

## Step 1: Create the Azure VM
1. Sign in to the [Azure Portal](https://portal.azure.com).
2. Click **Create a resource** → **Virtual Machine**.
3. Use these settings:
   - **Image:** Ubuntu Server 24.04 LTS (or 22.04 LTS)
   - **Size:** **`Standard_B2ms`** (2 vCPU, **8 GB RAM**) — fits all services comfortably
   - **Authentication type:** SSH public key (recommended)
   - **Username:** `azureuser`
   - **Public inbound ports:** Allow **SSH (22)**, **HTTP (80)**, **HTTPS (443)**
4. Click **Review + create** → **Create**.
5. Download the `.pem` SSH key file when prompted.

> **Security check:** Under your VM → **Networking**, make sure **ONLY** ports `22`, `80`, and `443` are open. Never open `3306`, `8081–8086`, `8090`, `8761`, or `9092`.

---

## Step 2: Set a Free Domain Name (for Automatic HTTPS)
Caddy needs a domain name to issue a free **Let's Encrypt HTTPS certificate**:
1. Open your VM in the Azure Portal.
2. Click the **Public IP address** link (or **Configuration** under Networking).
3. Enter a **DNS name label**, for example `my-exampulse`.
4. Click **Save**.
5. Copy your full domain name — it looks like:
   ```text
   my-exampulse.centralindia.cloudapp.azure.com
   ```

*(If you own a custom domain like `exam.mydomain.com`, add an `A` record pointing to the VM's public IP instead.)*

---

## Step 3: Connect to the VM via SSH
From Windows PowerShell (replace path and IP/domain):
```powershell
ssh -i "C:\path\to\your-key.pem" azureuser@my-exampulse.centralindia.cloudapp.azure.com
```

---

## Step 4: Install Docker and Add 2 GB Swap
Inside the Ubuntu VM terminal, run these commands one by one:

```bash
# Update packages
sudo apt update && sudo apt upgrade -y

# Install Docker Engine + Compose plugin
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER

# Add 2 GB swap so Docker image builds stay smooth on 8 GB RAM
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

Log out and reconnect so the `docker` group takes effect:
```bash
exit
```
SSH back in, then verify:
```bash
docker --version
docker compose version
```

---

## Step 5: Push Your Code to GitHub (Safely) and Clone It
1. On your computer, confirm `.env` is ignored (`.gitignore` already excludes `.env`, `target/`, `node_modules/`, `dist/`, `.zip`, `.log`).
2. Push this project folder to a **GitHub repository**.
3. On the Azure VM, clone your repo:
   ```bash
   git clone https://github.com/YOUR_USERNAME/YOUR_REPO.git exampulse
   cd exampulse
   ```

---

## Step 6: Create Your Server `.env` File
Copy the template and edit every secret:
```bash
cp .env.example .env
nano .env
```

Fill in:
- `DOMAIN` → your Azure DNS name (e.g. `my-exampulse.centralindia.cloudapp.azure.com`)
- `ALLOWED_ORIGIN_PATTERN` → `https://` + your domain
- `MYSQL_ROOT_PASSWORD` and `DB_PASSWORD` → same strong random password
- `JWT_SECRET` → at least 48 random characters
- `INTERNAL_API_KEY` → a strong random key
- `DEMO_ADMIN_PASSWORD`, `DEMO_FACULTY_PASSWORD`, `DEMO_STUDENT_PASSWORD` → **brand new strong passwords**

> Tip: You can generate strong random secrets in Ubuntu with:
> ```bash
> openssl rand -base64 32
> ```

Save and exit `nano`: press `Ctrl+O`, `Enter`, then `Ctrl+X`.

Lock down permissions on `.env`:
```bash
chmod 600 .env
```

---

## Step 7: Build and Start Everything
```bash
docker compose up -d --build
```
The first build takes about 5–10 minutes (it builds React + all 8 Java services inside Docker).

Check status:
```bash
docker compose ps
```
Wait 1–2 minutes until `mysql`, `kafka`, `eureka-server` show **`healthy`**, and all other containers show **`Up`**.

Check memory usage (should stay comfortably under 8 GB):
```bash
docker stats --no-stream
```

Check logs if anything looks stuck:
```bash
docker compose logs -f frontend
docker compose logs -f api-gateway
docker compose logs -f assessment-service
```
*(Press `Ctrl+C` to stop following logs.)*

---

## Step 8: Open Your Live HTTPS Website
Visit:
```text
https://my-exampulse.centralindia.cloudapp.azure.com
```
Caddy automatically fetches a trusted Let's Encrypt HTTPS certificate on the first request and redirects HTTP (`80`) → HTTPS (`443`).

---

## Memory Limits Summary (8 GB VM)
| Container | Java Heap / Config | Hard Limit |
|---|---|---|
| `mysql` | `--innodb-buffer-pool-size=256M` | `768m` |
| `kafka` | `-Xms256m -Xmx512m` | `896m` |
| `eureka-server` | `-Xms96m -Xmx224m` | `384m` |
| `api-gateway` | `-Xms96m -Xmx256m` | `448m` |
| `auth-service` | `-Xms96m -Xmx256m` | `448m` |
| `question-service` | `-Xms96m -Xmx256m` | `448m` |
| `exam-service` | `-Xms96m -Xmx256m` | `448m` |
| `assessment-service` | `-Xms128m -Xmx320m` | `512m` |
| `result-service` | `-Xms128m -Xmx320m` | `512m` |
| `notification-service` | `-Xms96m -Xmx256m` | `448m` |
| `frontend` (Caddy + React) | Static files + TLS proxy | `128m` |
| **Total max limit** | | **~5.3 GB** |

---

## Useful Maintenance Commands
```bash
# Update after pushing new code to GitHub
git pull && docker compose up -d --build

# Restart all services
docker compose restart

# Stop everything (keeps MySQL/Kafka/HTTPS certificate data in volumes)
docker compose down

# Backup all MySQL databases to a SQL file
docker exec exam-mysql sh -c 'mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" --all-databases' > backup.sql
```
