FROM swr.cn-north-4.myhuaweicloud.com/ddn-k8s/docker.io/node:16-alpine AS frontend-build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm config set registry https://registry.npmmirror.com && npm install
RUN chmod -R 755 node_modules/.bin
COPY . .
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
