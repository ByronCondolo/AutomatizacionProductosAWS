variable "region" {
  default = "us-east-1"
}

variable "tipo_instancia" {
  default = "t3.micro"
}

variable "numero_instancias" {
  default = 3

  validation {
    condition     = var.numero_instancias >= 3
    error_message = "Se requieren al menos 3 instancias."
  }
}

variable "db_nombre" {
  default = "productosdb"
}

variable "db_usuario" {
  default = "postgres"
}

variable "db_password" {
  description = "Mínimo 8 caracteres (solo para práctica)"
  default     = "postgres"
}

variable "repo_url" {
  description = "URL HTTPS de tu repositorio público, ej. https://github.com/usuario/productos-aws.git"
}

variable "nombre_llave" {
  description = "Opcional: par de llaves existente para entrar por SSH"
  default     = ""
}

variable "cidr_ssh" {
  description = "Opcional: tu IP para SSH, ej. 190.10.20.30/32"
  default     = ""
}
