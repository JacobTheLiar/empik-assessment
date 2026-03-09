#!/bin/bash

echo ""
echo "Stop all containers"
podman-compose down

echo ""
echo "Start Database pod"
podman-compose -f podman-compose.yaml -f podman-compose.override.yaml up -d db
