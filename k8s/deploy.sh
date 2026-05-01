#!/bin/bash
set -e

echo "=== Deploying Rugid-Account-Service to minikube ==="

if ! minikube status | grep -q "Running"; then
    minikube start --driver=docker --memory=4096 --cpus=2
fi

eval $(minikube docker-env)

echo "Building Docker image..."
docker build -f Dockerfile.local -t vixtor141/rugid-account-service:latest .

echo "Applying Kubernetes manifests..."
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/redis.yaml
kubectl apply -f k8s/deployment.yaml

kubectl rollout status deployment/postgres --timeout=120s
kubectl rollout status deployment/redis --timeout=60s
kubectl rollout status deployment/rugid-account-service --timeout=300s

echo ""
echo "=== Done ==="
minikube service rugid-account-service --url
