# hello-service

A minimal Spring Boot 4.1 (Java 21) service for learning GitOps, Helm and DevSecOps end to end.

```
GET /api/hello              → greeting + pod, namespace and node that served the request
GET /actuator/health/liveness
GET /actuator/health/readiness
```

## How it gets deployed
1. Push to `main`.
2. [`.github/workflows/ci.yml`](.github/workflows/ci.yml) calls the shared pipeline in `praveen19bits/platform-ci`: gitleaks → CodeQL → `mvn verify` → Trivy fs + hadolint → image build → Trivy image gate → push to Docker Hub → cosign sign + SBOM.
3. The pipeline commits the new image tag/digest to `praveen19bits/ops` → `gitops/envs/local/hello-service/values.yaml`.
4. ArgoCD (in the local kind cluster) sees the commit and rolls out the new version into the namespace `hello-service`.
5. http://hello-service.localtest.me/api/hello

Runtime config such as `GREETING` and replicas lives in the ops repo values file, not here. Changing it is a Git commit in ops, with no rebuild.

## Run locally
```bash
mvn spring-boot:run                    # http://localhost:8080/api/hello
docker build -t hello-service:local .  # same Dockerfile as CI
docker run --rm -p 8080:8080 --read-only --tmpfs /tmp hello-service:local
```

## Secrets this repo needs
`DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `OPS_REPO_TOKEN`. See `ops/docs/02-local-setup.md`.
