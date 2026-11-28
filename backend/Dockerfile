FROM node:20-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install --omit=dev
COPY src ./src
COPY sql ./sql
COPY data ./data
EXPOSE 4000
CMD ["npm", "start"]
