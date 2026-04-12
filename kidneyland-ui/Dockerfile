# --- Build Angular (production) ---
FROM node:20-alpine AS build

WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

# URL the *browser* uses to reach the API Gateway (host port when using docker compose publish)
ARG API_URL=http://localhost:8080
RUN sed -i "s|http://localhost:8080|${API_URL}|g" src/environments/environment.prod.ts

RUN npm run build -- --configuration=production

# --- Serve static files ---
FROM nginx:1.27-alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/kidneyland-ui/browser /usr/share/nginx/html

EXPOSE 80
