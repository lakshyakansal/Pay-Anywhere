# AWS starter architecture
Recommended: CloudFront + WAF + ACM + Route 53; ECS Fargate/EKS; RDS PostgreSQL Multi-AZ; ElastiCache Redis; MSK Kafka; ECR; Secrets Manager + KMS; private VPC subnets; CloudWatch and OpenTelemetry. The Terraform below creates ECR repositories only. It is not a deploy-ready banking environment. Never deploy sample credentials.
