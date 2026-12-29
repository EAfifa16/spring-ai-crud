# Spring AI CRUD - Kubernetes

This directory contains Kubernetes configuration for the Spring Boot + Spring AI application.

## Docker Image

`eafifa16/spring-practice:latest`

## Kubernetes Resources

1. Namespace
2. ConfigMap
3. Secret
4. Deployment
5. Service

## Deployment Commands

### Deploy All Resources

```bash
kubectl apply -f kubernetes/spring-ai.yaml
```

## Verify Deployment

```bash
kubectl get all -n spring-ai
```

### Check Pods

```bash
kubectl get pods -n spring-ai
```

### Check Deployment

```bash
kubectl describe deployment spring-ai-deployment -n spring-ai
```

## Delete Application

```bash
kubectl delete namespace spring-ai
```

## Kubernetes File Flow
```text
spring-ai.yaml
     |
     v
  Namespace
     |
     +---- ConfigMap
     |
     +---- Secret
     |
     +---- Deployment
              |
              v
           ReplicaSet
              |
              v
             Pod
              |
              v
          Container
         (Spring Boot)
              |
              v
           Service
              |
              v
       Application Access
```

**Flow:** One YAML file defines all resources → Deployment manages Pods → Service provides access to Pods.