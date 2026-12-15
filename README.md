# Cartful

A small shopping-cart demo with a modern Angular UI, Spring Boot 4 API, DynamoDB persistence, and asynchronous Kafka cart-change events.

## Architecture

- `frontend/` is a standalone Angular application. A browser-generated cart ID is kept in local storage.
- `backend/` serves the product catalog and cart REST API. Cart snapshots are stored in DynamoDB; every successful cart mutation is published to the `cart-events` Kafka topic without waiting for the broker.
- `infra/` contains a local Docker Compose stack and Kubernetes resources for EKS. For AWS, provision DynamoDB and Kafka (for example, Amazon MSK) separately and grant the backend pod access through IRSA.

## Run locally

Requirements: Java 17+, Maven 3.9+, Node.js 20.19+ (or 22.12+), npm, and Docker Compose.

1. Start the local DynamoDB and Kafka services:

   ```sh
   docker compose -f infra/docker-compose.yml up -d
   ```

2. In another terminal, run the API:

   ```sh
   cd backend
   AWS_DYNAMODB_ENDPOINT=http://localhost:8000 mvn spring-boot:run
   ```

   The API listens on `http://localhost:8080`. When `AWS_DYNAMODB_ENDPOINT` is set, the backend uses local credentials and creates the configured DynamoDB table if it does not exist.

3. In another terminal, run the Angular UI:

   ```sh
   cd frontend
   npm install
   npm start
   ```

   Open `http://localhost:4200`. The development server proxies `/api` requests to the backend.

The local stack uses DynamoDB Local on port `8000` and Kafka on port `9092`. For a quick API check, try `curl http://localhost:8080/api/products`.

Run backend tests with `cd backend && mvn test`; verify the UI build with `cd frontend && npm ci && npm run build`.

## Deploy to EKS

Build and push the backend and frontend images to a registry reachable by your cluster, then update the image values in `infra/k8s/backend.yaml` and `infra/k8s/frontend.yaml`. Create the DynamoDB table before deploying (partition key `cartId`, string type), and configure an MSK cluster or another Kafka endpoint reachable from the cluster.

1. Configure the backend image, frontend image, and IRSA role ARN in the manifests. The role needs `dynamodb:GetItem` and `dynamodb:PutItem` for the table. The pod uses the AWS SDK default credential chain; do not put AWS credentials in Kubernetes manifests.
2. Set `KAFKA_BOOTSTRAP_SERVERS` to the reachable Kafka brokers and pre-create the `cart-events` topic if broker-side topic auto-creation is disabled. Configure TLS/SASL using your cluster's secret-management approach if required.
3. Update the example host in `infra/k8s/ingress.yaml` and make sure the AWS Load Balancer Controller is installed in the cluster.
4. Apply the manifests:

   ```sh
   kubectl apply -f infra/k8s/namespace.yaml
   kubectl apply -f infra/k8s/backend.yaml -f infra/k8s/frontend.yaml -f infra/k8s/ingress.yaml
   ```

   The frontend service routes `/api` to the backend through its NGINX proxy. The sample Ingress uses the AWS Load Balancer Controller; add TLS configuration for public access as appropriate for your cluster.

For production, use managed Kafka (such as Amazon MSK), private networking, least-privilege IAM, TLS, and externally managed secrets. The manifests are a starting point for a sample, not a production security baseline.
