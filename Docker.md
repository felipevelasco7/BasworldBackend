# Docker Config explained

This is the public IP of the VM:
145.220.72.102

Each repo has a dockerfile to build the image

Build the frontend image passing it the correct IP from the VM
using the buildx command to build for both platforms (replace felipevelasco753 with your dockerhub username)
```
docker buildx build \
--platform linux/amd64,linux/arm64 \
--build-arg NEXT_PUBLIC_API_URL=http://145.220.72.102:8080 \
-t felipevelasco753/basworld-frontend-main:latest \
--push .
```

Build the backend image and push it to dockerhub
```
docker buildx build \
--platform linux/amd64,linux/arm64 \
-t felipevelasco753/basworld-backend:latest \
--push .
```



## Running the containers from the VM
you need to have docker-compose installed and this docker-compose.yml file:
```
sudo vim docker-compose.yml
#paste the following, to enter the INSERT MODE press i, then paste the code, and press ESC :wq ENTER to exit the INSERT MODE and save the file
```
This pulls the images from my docker hub repo and also creates the database container with the user and password (CHANGE THESE)
```aiignore
version: "3.9"

services:
  backend:
    image: felipevelasco753/basworld-backend:latest
    container_name: springboot-api
    ports:
      - "8080:8080"
    environment:
     # activate the dev profile
      SPRING_PROFILES_ACTIVE: dev
      # Remove later if defined in application-dev.properties
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/app_db
      SPRING_DATASOURCE_USERNAME: app_user
      SPRING_DATASOURCE_PASSWORD: app_password
    depends_on:
      db:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 10s
      timeout: 5s
      retries: 5

  frontend:
    image: felipevelasco753/basworld-frontend-ip:latest
    container_name: nextjs-app
    ports:
      - "3000:3000"
    depends_on:
      - backend

  db:
    image: mysql:8
    container_name: mysql-db
    restart: always
    environment:
      MYSQL_DATABASE: app_db
      MYSQL_USER: app_user_CHANGE_THIS
      MYSQL_PASSWORD: app_password_CHANGE_THIS
      MYSQL_ROOT_PASSWORD: rootpassword_CHANGE_THIS
    ports:
      - "3306:3306"
    volumes:
      - db_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      timeout: 5s
      retries: 20

volumes:
  db_data:

```
From the VM docker-compose up the containers using the following command
```
 sudo docker-compose up -d
```

git checkout main   
git fetch
git pull origin main        
git checkout
git fetch origin    
git rebase origin/main 

I also had to create application-dev.properties and application-test.properties files for each environment, this was because the deployed version is using MySQL and the local is tested with H2, so the CI pipeline was failing when pushing this branch with the docker configs.

I added the annotation @ActiveProfiles("test") to the class BasWorldBackendApplicationTests 
and in the compose #activate the dev profile
SPRING_PROFILES_ACTIVE: dev

for the frontend i had to install:
```
# On BasWorld VM (145.220.72.102)
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt-get install -y nodejs
sudo npm install -g pnpm
```
for the tests to run


## CI/CD deploy fix (summary)

### 1) SSH deploy failing (libcrypto / invalid key)

The GitLab file variable for the private key was being corrupted. Fix:

Store the SSH key as base64 in GitLab (SSH_PRIVATE_KEY_B64).
Decode it in the deploy job and chmod 600 before ssh.
Use docker compose down before up to avoid container name conflicts.

Debug commands we used:
- `wc -c ~/.ssh/deploy_key`
- `ssh-keygen -lf ~/.ssh/deploy_key`


### 2) Docker Hub push failures

Pushing to Docker Hub failed (rate limits / auth), so we switched to a private registry on the VM.

Frontend and backend now push to 145.220.72.102:5000 and the VM pulls from there.

```
docker login 145.220.72.102:5000
docker build -t 145.220.72.102:5000/basworld-frontend:latest .
docker push 145.220.72.102:5000/basworld-frontend:latest

docker build -t 145.220.72.102:5000/basworld-backend-main:latest .
docker push 145.220.72.102:5000/basworld-backend-main:latest
```

### 3) Private registry setup
Run on the VM:

```sudo mkdir -p /opt/registry-data

sudo docker run -d \
  --restart=always \
  --name registry \
  -p 5000:5000 \
  -v /opt/registry-data:/var/lib/registry \
  registry:2
  ```


### and this is the updated compose file in the VM:
```
version: "3.9"
services:
  backend:
    image: 145.220.72.102:5000/basworld-backend-main:latest
    container_name: springboot-api
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/app_db
      SPRING_DATASOURCE_USERNAME: app_user_EXAMPLE
      SPRING_DATASOURCE_PASSWORD: app_password_EXAMPLE
    depends_on:
      db:
        condition: service_healthy
    healthcheck:
      test: ["CMD-SHELL", "wget -qO- http://localhost:8080/actuator/health || exit 1"]
      interval: 10s
      timeout: 5s
      retries: 10
      start_period: 60s
  frontend:
    image: 145.220.72.102:5000/basworld-frontend:latest
    container_name: nextjs-app
    ports:
      - "3000:3000"
    environment:
      NEXT_PUBLIC_API_URL: http://145.220.72.102:8080
    depends_on:
      backend:
        condition: service_healthy
  db:
    image: 145.220.72.102:5000/mysql:8
    container_name: mysql-db
    restart: always
    environment:
      MYSQL_DATABASE: app_db
      MYSQL_USER: app_user_EXAMPLE
      MYSQL_PASSWORD: app_password_EXAMPLE
      MYSQL_ROOT_PASSWORD: rootpassword_EXAPMLE
    ports:
      - "3306:3306"
    volumes:
      - db_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      timeout: 5s
      retries: 20
volumes:
  db_data:
  ```


### 4) Base images (registry install + check)

The VM could not pull from Docker Hub (TLS interception), so we installed the base images manually via docker save/docker load

offline load to the VM:
On a machine with Docker Hub access

```
docker pull gradle:8.7-jdk21
docker pull eclipse-temurin:21-jre-alpine
docker save -o gradle_8.7-jdk21.tar gradle:8.7-jdk21
docker save -o temurin_21-jre-alpine.tar eclipse-temurin:21-jre-alpine

```

Copy to VM
```
scp gradle_8.7-jdk21.tar temurin_21-jre-alpine.tar ubuntu@145.220.72.102:/tmp/
```
On the VM (move to home so it is easy to load):

`sudo mv /tmp/gradle_8.7-jdk21.tar /tmp/temur
`

On the VM
```
docker load -i /tmp/gradle_8.7-jdk21.tar
docker load -i /tmp/temurin_21-jre-alpine.tar
```