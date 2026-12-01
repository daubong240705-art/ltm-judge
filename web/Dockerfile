FROM node:22-bookworm-slim AS deps
WORKDIR /repo/web
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

FROM node:22-bookworm-slim AS tools
WORKDIR /repo
COPY --from=deps /repo/web/package.json /repo/web/package-lock.json ./web/
COPY --from=deps /repo/web/node_modules ./web/node_modules
USER node

FROM deps AS build
ARG NEXT_PUBLIC_APP_VERSION=dev
ENV NEXT_PUBLIC_APP_VERSION=$NEXT_PUBLIC_APP_VERSION
ENV NEXT_TELEMETRY_DISABLED=1
COPY . .
RUN npm run build

FROM node:22-bookworm-slim AS runtime
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 HOSTNAME=0.0.0.0 PORT=3000
COPY --from=build --chown=node:node /repo/web/.next/standalone ./
COPY --from=build --chown=node:node /repo/web/.next/static ./.next/static
COPY --from=build --chown=node:node /repo/web/public ./public
USER node
EXPOSE 3000
CMD ["node", "server.js"]
