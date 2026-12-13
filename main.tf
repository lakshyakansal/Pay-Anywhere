terraform {
 required_version = ">= 1.6.0"
 required_providers { aws = { source = "hashicorp/aws", version = "~> 5.0" } }
}
provider "aws" { region = var.aws_region }
variable "aws_region" { type = string default = "us-east-1" }
variable "project_name" { type = string default = "pay-anywhere" }
resource "aws_ecr_repository" "services" {
 for_each = toset(["identity-service","ledger-service","payment-service","fraud-service","web"])
 name = "${var.project_name}/${each.key}"
 image_tag_mutability = "IMMUTABLE"
 image_scanning_configuration { scan_on_push = true }
}
output "ecr_repository_urls" { value = { for k,v in aws_ecr_repository.services : k => v.repository_url } }
