# Stage 1: Сборка
FROM node:20-alpine as build-stage
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# Передаем URL API на этапе сборки (если используете Vite)
ARG VITE_API_URL=/api
ENV VITE_API_URL=$VITE_API_URL
RUN npm run build

# Stage 2: Раздача через Nginx
FROM nginx:stable-alpine
# Копируем билд из первого стейджа
COPY --from=build-stage /app/dist /usr/share/nginx/html
# Копируем конфиг (создадим его ниже)
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
