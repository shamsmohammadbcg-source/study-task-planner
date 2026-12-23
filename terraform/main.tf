terraform {
  required_version = "~> 1.14.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }

  backend "s3" {}
}

provider "aws" {
  region = "eu-central-1"

  default_tags {
    tags = {
      Project     = "StudyTaskPlanner"
      Environment = "demo"
      ManagedBy   = "Terraform"
    }
  }
}

resource "aws_ecr_repository" "app" {
  name                 = "study-task-planner"
  image_tag_mutability = "IMMUTABLE"

  image_scanning_configuration {
    scan_on_push = true
  }

  encryption_configuration {
    encryption_type = "AES256"
  }
}

output "ecr_repository_url" {
  description = "URL of the application container registry"
  value       = aws_ecr_repository.app.repository_url
}
