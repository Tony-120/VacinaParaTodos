terraform {
  required_version = "= 1.17.3"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "4.7.0"
    }
  }
}

# Development only. Uses the local Docker daemon; never a cloud provider.
provider "docker" {}

variable "mysql_port" {
  description = "Host loopback port for the development database."
  type        = number
  default     = 13306

  validation {
    condition     = var.mysql_port >= 1024 && var.mysql_port <= 65535 && floor(var.mysql_port) == var.mysql_port
    error_message = "Choose an integer port from 1024 to 65535."
  }
}

resource "docker_network" "dev" {
  name = "vacina-dev-net"
}

resource "docker_image" "mysql" {
  name         = "mysql:8.4.13.1"
  keep_locally = true
}

resource "docker_container" "mysql" {
  name           = "vacina-dev-mysql"
  image          = docker_image.mysql.image_id
  restart        = "no"
  must_run       = true
  remove_volumes = true
  wait           = true
  wait_timeout   = 180

  # Passwords are in local files, NOT Terraform variables or state.
  env = [
    "MYSQL_DATABASE=vacina_dev",
    "MYSQL_USER=vacina_app",
    "MYSQL_ROOT_HOST=localhost",
    "MYSQL_ROOT_PASSWORD_FILE=/run/vacina-secrets/root-password",
    "MYSQL_PASSWORD_FILE=/run/vacina-secrets/app-password"
  ]

  networks_advanced {
    name = docker_network.dev.name
  }

  ports {
    internal = 3306
    external = var.mysql_port
    ip       = "127.0.0.1"
    protocol = "tcp"
  }

  mounts {
    type      = "bind"
    source    = abspath("${path.module}/.secrets")
    target    = "/run/vacina-secrets"
    read_only = true
  }

  mounts {
    type      = "bind"
    source    = abspath("${path.module}/schema.sql")
    target    = "/docker-entrypoint-initdb.d/01-schema.sql"
    read_only = true
  }

  security_opts = ["no-new-privileges:true"]

  healthcheck {
    test         = ["CMD", "mysqladmin", "ping", "-h", "127.0.0.1", "--silent"]
    interval     = "5s"
    timeout      = "3s"
    retries      = 30
    start_period = "30s"
  }
}

output "jdbc_url" {
  description = "Loopback URL only. Self-signed TLS is acceptable for this local isolated lab."
  value       = "jdbc:mysql://127.0.0.1:${var.mysql_port}/vacina_dev?sslMode=REQUIRED&connectTimeout=5000&socketTimeout=10000"
}
