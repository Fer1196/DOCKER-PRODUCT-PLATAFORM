terraform {
  required_providers {
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "~> 2.23"
    }
  }
}

provider "kubernetes" {
  config_path = "~/.kube/config"
}

# ─── Namespace ─────────────────────────────────────────────────────────────────
resource "kubernetes_namespace" "plataforma" {
  metadata {
    name = "plataforma"
  }
}

# ─── Secret ────────────────────────────────────────────────────────────────────
resource "kubernetes_secret" "app_secrets" {
  metadata {
    name      = "app-secrets"
    namespace = kubernetes_namespace.plataforma.metadata[0].name
  }

  data = {
    jwt-secret  = var.jwt_secret
    db-user     = var.db_user
    db-password = var.db_password
  }
}

# ─── Variables ─────────────────────────────────────────────────────────────────
variable "jwt_secret" {
  description = "JWT signing secret"
  sensitive   = true
  default     = "claveSecretaSuperSeguraDe256BitsParaJWT!!123456789"
}

variable "db_user" {
  description = "PostgreSQL user"
  default     = "postgres"
}

variable "db_password" {
  description = "PostgreSQL password"
  sensitive   = true
  default     = "postgres"
}

variable "replicas" {
  description = "Number of replicas per service"
  default     = 2
}

# ─── Outputs ───────────────────────────────────────────────────────────────────
output "namespace" {
  value = kubernetes_namespace.plataforma.metadata[0].name
}
