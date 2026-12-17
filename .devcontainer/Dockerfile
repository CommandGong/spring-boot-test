FROM mcr.microsoft.com/devcontainers/java:1-17-bookworm

RUN rm -f /etc/apt/sources.list.d/yarn.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends maven default-mysql-client \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*
g
